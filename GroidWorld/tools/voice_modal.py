"""Groid Cinematics boss voices, cloned on Modal GPUs (Papon's app, profile melvinczyk; its model cache volume shared): Qwen3-TTS-12Hz-1.7B-Base clones the
reference recording, Whisper checks every take. Driven by tools/gen_boss_voice.py, which calls these
functions through `modal run`; nothing here runs on the Mac.

  transcribe(audio)                    Whisper (small by default, see WHISPER) on the reference: the text, with word timings
  clone(ref, ref_text, lines, takes)   `takes` takes of every line (different seeds), each transcribed
                                       back so the caller can keep the one that says the line best, with how sure
                                       Whisper was of each word (conf: the mean, minconf: the least: how clearly it
                                       is said; 2026-10-05, the user: "some lines sound jumbled or poorly articulated")
  clarity(clips)                       the same check on lines already built (tools/voice_clarity.py)
"""
import io
import os

import modal

app = modal.App('groidcine-voice')

image = (
    modal.Image.debian_slim(python_version='3.12')
    .apt_install('ffmpeg', 'sox', 'libsox-dev')
    .pip_install('qwen-tts', 'openai-whisper', 'soundfile', 'numpy')
)
cache = modal.Volume.from_name('papon-voice-cache', create_if_missing=True)

TTS_MODEL = 'Qwen/Qwen3-TTS-12Hz-1.7B-Base'
# the GPU every function runs on: an L4 by default (the cheapest that runs the 1.7B model in bf16 with Whisper beside it; slower
# than the L40S, cheaper a line). GROIDCINE_GPU=L40S for speed.
GPU = os.environ.get('GROIDCINE_GPU', 'L4')

# COST FIRST (2026-10-08, the user: "do the most to reduce usage cost on Modal, prioritize cost rather than performance"): the cheapest
# GPU that holds the model (an L4, 24 GB), the small Whisper (only used to pick takes), and callers send every line to ONE container
# (the models load once) with few takes. GROIDCINE_GPU / GROIDCINE_WHISPER override for a job that really needs more.
WHISPER = os.environ.get('GROIDCINE_WHISPER', 'small')


def line_tokens(text):
    """How long the model may run for one line, from that line's own text: a generous speech rate over its words, plus a
    constant for every dot (the model holds a pause open in tokens). Kept in step with voice_clone.line_tokens: this
    image cannot import it."""
    return int(30 * len(text.split()) + 12 * text.count('.') + 60)


def _whisper():
    import os
    os.environ.setdefault('HF_HOME', '/data/hf')
    import whisper
    return whisper.load_model(WHISPER, download_root='/data/whisper')


def _wav_bytes(data, sr):
    import soundfile
    buf = io.BytesIO()
    soundfile.write(buf, data, sr, format='WAV', subtype='PCM_16')
    return buf.getvalue()


def _load(audio_bytes):
    """Any format ffmpeg reads, to mono float32 at 24 kHz."""
    import subprocess
    import numpy as np
    out = subprocess.run(['ffmpeg', '-loglevel', 'error', '-i', 'pipe:0', '-ac', '1', '-ar', '24000', '-f', 'f32le', 'pipe:1'],
                         input=audio_bytes, capture_output=True, check=True).stdout
    return np.frombuffer(out, dtype=np.float32).copy(), 24000


@app.function(image=image, gpu=GPU, volumes={'/data': cache}, timeout=1800)
def transcribe(audio_bytes: bytes, language: str = None) -> dict:
    import tempfile
    model = _whisper()
    with tempfile.NamedTemporaryFile(suffix='.audio') as f:
        f.write(audio_bytes)
        f.flush()
        r = model.transcribe(f.name, language=language, word_timestamps=True)
    cache.commit()
    return {'text': r['text'], 'language': r['language'],
            'segments': [{'start': s['start'], 'end': s['end'], 'text': s['text'],
                          'words': [{'w': w['word'], 's': w['start'], 'e': w['end']} for w in s.get('words', [])]}
                         for s in r['segments']]}


@app.function(image=image, gpu=GPU, volumes={'/data': cache}, timeout=3600)
def clone(refs: dict, lines: list, takes: int = 4, max_new_tokens: int = None) -> dict:
    """refs: {name: [audio bytes, transcript]}, the voices to clone (the same speaker, read calm or worked
    up: the clone copies the delivery of the clip it is given).
    lines: [{'id', 'text', 'ref', 'language' / 'stt' (optional: what the TTS speaks and Whisper hears), 'instruct' (optional), 'gen' (optional sampling kwargs: 'max_new_tokens' is the line's own token budget; a line
    without one is sized from its own text, never from the longest line beside it), 'seed0' (optional:
    the first take's seed index, to add takes to a line without repeating any)}].
    max_new_tokens (optional): a default budget for the lines that carry none of their own.
    Returns {id: [{'wav': bytes, 'heard': str, 'seconds': float, 'sim': float}]}."""
    import os
    os.environ['HF_HOME'] = '/data/hf'
    import tempfile
    import numpy as np
    import torch
    from qwen_tts import Qwen3TTSModel

    model = Qwen3TTSModel.from_pretrained(TTS_MODEL, device_map='cuda:0', dtype=torch.bfloat16, attn_implementation='sdpa')
    stt = _whisper()

    def embedding(p):
        # the speaker vector out of a clone prompt (x-vector mode), for comparing takes with the reference
        items = p if isinstance(p, (list, tuple)) else [p]
        it = items[0]
        fields = it.items() if isinstance(it, dict) else ((n, getattr(it, n, None)) for n in dir(it) if not n.startswith('__'))
        for name, v in fields:
            if torch.is_tensor(v) and ('spk' in name or 'speaker' in name or 'xvec' in name or 'embed' in name):
                return v.detach().float().flatten().cpu()
        return None

    prompts, embs = {}, {}
    for name, (audio, text) in refs.items():
        ref = _load(audio)
        prompts[name] = model.create_voice_clone_prompt(ref_audio=ref, ref_text=text, x_vector_only_mode=False)
        embs[name] = embedding(model.create_voice_clone_prompt(ref_audio=ref, x_vector_only_mode=True))
    out = {}
    for line in lines:
        out[line['id']] = []
        gen = dict(line.get('gen') or {})
        # a line is given the tokens its own text needs: the model stops early on a shared cap, and a line of dots,
        # which it holds open as a pause, is stopped mid-word
        if 'max_new_tokens' not in gen:
            gen['max_new_tokens'] = max_new_tokens or line_tokens(line['text'])
        if line.get('instruct'):
            # the Base model's generate takes an instruction prompt too (the VoiceDesign/CustomVoice models are
            # trained on them): a nudge toward the delivery
            gen['instruct_ids'] = [model._tokenize_texts([model._build_instruct_text(line['instruct'])])[0]]
        for k in range(line.get('seed0', 0), line.get('seed0', 0) + takes):
            torch.manual_seed(1000 * k + 7)
            np.random.seed(1000 * k + 7)
            if 'temperature' in (line.get('gen') or {}):
                # each take a little warmer or cooler than the next: more variety in the delivery to pick from
                gen['temperature'] = line['gen']['temperature'] + 0.07 * ((k % 3) - 1)
            wavs, sr = model.generate_voice_clone(text=line['text'], language=line.get('language', 'English'),
                                                  voice_clone_prompt=prompts[line['ref']], **gen)
            wav = np.asarray(wavs[0], dtype=np.float32)
            with tempfile.NamedTemporaryFile(suffix='.wav') as f:
                f.write(_wav_bytes(wav, sr))
                f.flush()
                r = stt.transcribe(f.name, language=line.get('stt', 'en'), word_timestamps=True)
                heard = r['text'].strip()
                probs = [w['probability'] for s in r['segments'] for w in s.get('words', [])]
                # each word's start and end (s): where a padded line's own last word ends, so the pad can be cut off
                spans = [[w['word'].strip(), round(float(w['start']), 3), round(float(w['end']), 3)] for s in r['segments'] for w in s.get('words', [])]
            conf = float(sum(probs) / len(probs)) if probs else 0.0
            minconf = float(min(probs)) if probs else 0.0
            sim = None
            if embs[line['ref']] is not None:
                e = embedding(model.create_voice_clone_prompt(ref_audio=(wav, sr), x_vector_only_mode=True))
                sim = float(torch.nn.functional.cosine_similarity(e, embs[line['ref']], dim=0))
            out[line['id']].append({'wav': _wav_bytes(wav, sr), 'heard': heard, 'seconds': len(wav) / sr, 'sim': sim, 'conf': conf, 'minconf': minconf,
                                    'words': spans})
            print(line['id'], k, round(len(wav) / sr, 2), sim and round(sim, 3), round(conf, 2), '|', heard, flush=True)
    cache.commit()
    return out


@app.function(image=image, gpu=GPU, volumes={'/data': cache}, timeout=1800)
def clarity(clips: dict, language: str = 'en') -> dict:
    """clips: {id: audio bytes}. Returns {id: {'heard', 'conf', 'minconf', 'words': [[word, probability], ...]}}: how
    clearly each line is said, as Whisper hears it (a word it is unsure of is a word a player will miss)."""
    import tempfile
    stt = _whisper()
    out = {}
    for cid, audio in clips.items():
        with tempfile.NamedTemporaryFile(suffix='.audio') as f:
            f.write(audio)
            f.flush()
            r = stt.transcribe(f.name, language=language, word_timestamps=True)
        words = [[w['word'].strip(), float(w['probability'])] for s in r['segments'] for w in s.get('words', [])]
        probs = [p for _, p in words]
        out[cid] = {'heard': r['text'].strip(), 'conf': float(sum(probs) / len(probs)) if probs else 0.0,
                    'minconf': float(min(probs)) if probs else 0.0, 'words': words}
    cache.commit()
    return out


@app.function(image=image, gpu=GPU, volumes={'/data': cache}, timeout=1800)
def similarity(refs: dict, clips: dict) -> dict:
    """refs: {name: [audio bytes, transcript]}; clips: {id: audio bytes} (any format ffmpeg reads).
    Returns {id: {ref name: cosine similarity of the speaker vectors}}: which built lines drifted off his voice."""
    import os
    os.environ['HF_HOME'] = '/data/hf'
    import torch
    from qwen_tts import Qwen3TTSModel

    model = Qwen3TTSModel.from_pretrained(TTS_MODEL, device_map='cuda:0', dtype=torch.bfloat16, attn_implementation='sdpa')

    def embedding(audio):
        p = model.create_voice_clone_prompt(ref_audio=audio, x_vector_only_mode=True)
        it = (p if isinstance(p, (list, tuple)) else [p])[0]
        fields = it.items() if isinstance(it, dict) else ((n, getattr(it, n, None)) for n in dir(it) if not n.startswith('__'))
        for name, v in fields:
            if torch.is_tensor(v) and ('spk' in name or 'speaker' in name or 'xvec' in name or 'embed' in name):
                return v.detach().float().flatten().cpu()
        return None

    embs = {name: embedding(_load(audio)) for name, (audio, _) in refs.items()}
    out = {}
    for cid, audio in clips.items():
        e = embedding(_load(audio))
        out[cid] = {n: float(torch.nn.functional.cosine_similarity(e, r, dim=0)) for n, r in embs.items()}
    return out


DESIGN_MODEL = 'Qwen/Qwen3-TTS-12Hz-1.7B-VoiceDesign'


@app.function(image=image, gpu=GPU, volumes={'/data': cache}, timeout=3600)
def design(lines: list, takes: int = 4) -> dict:
    """A voice made from a description (the VoiceDesign model: no reference recording; the Obliterator's machine voice).
    lines: [{'id', 'text', 'instruct' (the voice and how it is said), 'seed0' (optional), 'gen' (optional sampling kwargs)}].
    Returns {id: [{'wav': bytes, 'heard': str, 'seconds': float, 'conf': float, 'minconf': float}]}, each take transcribed back."""
    import os
    os.environ['HF_HOME'] = '/data/hf'
    import tempfile
    import numpy as np
    import torch
    from qwen_tts import Qwen3TTSModel

    model = Qwen3TTSModel.from_pretrained(DESIGN_MODEL, device_map='cuda:0', dtype=torch.bfloat16, attn_implementation='sdpa')
    stt = _whisper()
    out = {}
    for line in lines:
        out[line['id']] = []
        gen = dict(line.get('gen') or {})
        for k in range(line.get('seed0', 0), line.get('seed0', 0) + takes):
            torch.manual_seed(1000 * k + 11)
            np.random.seed(1000 * k + 11)
            if 'temperature' in (line.get('gen') or {}):
                gen['temperature'] = line['gen']['temperature'] + 0.07 * ((k % 3) - 1)
            wavs, sr = model.generate_voice_design(text=line['text'], instruct=line['instruct'], language=line.get('language', 'English'), **gen)
            wav = np.asarray(wavs[0], dtype=np.float32)
            with tempfile.NamedTemporaryFile(suffix='.wav') as f:
                f.write(_wav_bytes(wav, sr))
                f.flush()
                r = stt.transcribe(f.name, language=line.get('stt', 'en'), word_timestamps=True)
                heard = r['text'].strip()
                probs = [w['probability'] for s in r['segments'] for w in s.get('words', [])]
                # each word's start and end (s): where a padded line's own last word ends, so the pad can be cut off
                spans = [[w['word'].strip(), round(float(w['start']), 3), round(float(w['end']), 3)] for s in r['segments'] for w in s.get('words', [])]
            conf = float(sum(probs) / len(probs)) if probs else 0.0
            minconf = float(min(probs)) if probs else 0.0
            out[line['id']].append({'wav': _wav_bytes(wav, sr), 'heard': heard, 'seconds': len(wav) / sr, 'conf': conf, 'minconf': minconf})
            print(line['id'], k, round(len(wav) / sr, 2), round(conf, 2), '|', heard, flush=True)
    cache.commit()
    return out
