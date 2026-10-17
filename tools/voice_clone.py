#!/usr/bin/env python3
"""Cloned boss voices on this machine's GPU (Papon's pipeline, without Modal): Qwen3-TTS-12Hz Base clones a reference
recording of the boss, Whisper checks every take, and the speaker embedding scores it against the reference.

Used by tools/gen_voice.py for bosses whose engine is 'clone'. Run with the tools venv (CUDA torch, qwen-tts, demucs,
faster-whisper):
  tools/.cache/venv/Scripts/python tools/gen_voice.py helvar

  references(boss)         the boss's own recorded lines, cut out of his mod's jar, the music and effects under them taken
                           off by demucs (htdemucs vocals), the speech found by Whisper: [(wav 24 kHz, transcript), ...]
  clone(boss, lines, n)    n takes a line (different seeds), each transcribed back (heard, conf, minconf) and scored
                           against the reference voice (sim); cached as tools/.cache/voice/<boss>/takes/<line>_<k>.wav
Models: TTS_MODEL (Qwen/Qwen3-TTS-12Hz-1.7B-Base; GROIDCINE_TTS overrides, e.g. the 0.6B), Whisper medium.en (CPU).
The RTX 2080 has no bf16: the model runs in fp16, falling back to fp32 if fp16 gives silence or NaNs.
"""
import io
import json
import os
import re
import subprocess
import sys
import tempfile
import zipfile

import numpy as np
import soundfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CACHE = os.path.join(ROOT, 'tools/.cache/voice')
TTS_MODEL = os.environ.get('GROIDCINE_TTS', 'Qwen/Qwen3-TTS-12Hz-1.7B-Base')
SR = 24000

# Where each cloned boss's reference lines come from: a jar in libs/ (the pack's own copy) and the sounds in it. The clips
# carry music and effects under the voice; demucs lifts the voice out, and only what Whisper hears as words is kept.
SOURCES = {
    'helvar': ('libs/block_factorys_bosses-2.1.2.jar', 'assets/block_factorys_bosses/sounds/knight/',
               ['intro', 'resurrection', 'attack_voiceline', 'death']),
}


def _ffmpeg_load(data, sr=SR):
    out = subprocess.run(['ffmpeg', '-loglevel', 'error', '-i', 'pipe:0', '-ac', '1', '-ar', str(sr), '-f', 'f32le', 'pipe:1'],
                         input=data, capture_output=True, check=True).stdout
    return np.frombuffer(out, dtype=np.float32).copy()


_WHISPER = None


def whisper():
    global _WHISPER
    if _WHISPER is None:
        from faster_whisper import WhisperModel
        _WHISPER = WhisperModel('medium.en', device='cpu', compute_type='int8')
    return _WHISPER


def transcribe(y, sr=SR):
    """Whisper on a clip: (text, [(word, start, end, probability)])."""
    import librosa
    y16 = librosa.resample(y.astype(np.float32), orig_sr=sr, target_sr=16000) if sr != 16000 else y.astype(np.float32)
    segs, _ = whisper().transcribe(y16, word_timestamps=True, language='en', beam_size=5, vad_filter=False,
                                   condition_on_previous_text=False)
    words, text = [], []
    for s in segs:
        text.append(s.text)
        for w in (s.words or []):
            words.append((w.word.strip(), w.start, w.end, w.probability))
    return ''.join(text).strip(), words


def _demucs_vocals(y, sr=SR):
    """The voice alone (htdemucs, two stems)."""
    import torch
    from demucs.pretrained import get_model
    from demucs.apply import apply_model
    import librosa
    model = get_model('htdemucs')
    model.eval()
    x = librosa.resample(y, orig_sr=sr, target_sr=model.samplerate)
    wav = torch.tensor(np.stack([x, x]), dtype=torch.float32)[None]
    dev = 'cuda' if torch.cuda.is_available() else 'cpu'
    with torch.no_grad():
        out = apply_model(model, wav.to(dev), device=dev, split=True, overlap=0.25)[0]
    voc = out[model.sources.index('vocals')].mean(0).cpu().numpy()
    return librosa.resample(voc, orig_sr=model.samplerate, target_sr=sr)


def references(boss):
    """[(wav, transcript)] for the boss, cached in tools/.cache/voice/<boss>/ref/ (ref.json lists them)."""
    d = os.path.join(CACHE, boss, 'ref')
    meta_path = os.path.join(d, 'ref.json')
    if os.path.exists(meta_path):
        meta = json.load(open(meta_path, encoding='utf-8'))
        return [(soundfile.read(os.path.join(d, m['file']), dtype='float32')[0], m['text']) for m in meta]
    if boss in FILE_SOURCES:
        # a recording of the voice on disk, cut into clean stretches of speech (no music under it: no demucs)
        path, cuts = FILE_SOURCES[boss]
        path = os.path.expanduser(path)
        if not os.path.exists(path):
            raise RuntimeError('%s: the reference recording is not there (%s): listen to it and set the cuts in '
                               "FILE_SOURCES['%s'] (tools/voice_clone.py)" % (boss, path, boss))
        os.makedirs(d, exist_ok=True)
        meta = []
        full = _ffmpeg_load(open(path, 'rb').read())
        for i, (a, b, text) in enumerate(cuts):
            clip = full[int(a * SR):int(b * SR)]
            f = '%s_%d.wav' % (boss, i)
            soundfile.write(os.path.join(d, f), clip / (np.abs(clip).max() + 1e-9) * 0.9, SR, subtype='PCM_16')
            meta.append({'file': f, 'text': text, 'seconds': round(len(clip) / SR, 2)})
        json.dump(meta, open(meta_path, 'w', encoding='utf-8'), indent=1)
        return [(soundfile.read(os.path.join(d, m['file']), dtype='float32')[0], m['text']) for m in meta]
    jar, folder, names = SOURCES[boss]
    os.makedirs(d, exist_ok=True)
    meta = []
    with zipfile.ZipFile(os.path.join(ROOT, jar)) as z:
        for name in names:
            y = _ffmpeg_load(z.read(folder + name + '.ogg'))
            voc = _demucs_vocals(y)
            soundfile.write(os.path.join(d, name + '_vocals.wav'), voc, SR, subtype='PCM_16')
            text, words = transcribe(voc)
            # the speech: from the first word heard to the last, kept whole, a breath either side
            good = [w for w in words if w[3] > 0.25 and re.search(r'[A-Za-z]', w[0])]
            if not good:
                print('ref %-16s nothing heard' % name)
                continue
            a = max(0, int((good[0][1] - 0.15) * SR))
            b = min(len(voc), int((good[-1][2] + 0.3) * SR))
            clip = voc[a:b]
            clip = clip / (np.abs(clip).max() + 1e-9) * 0.9
            spoken = ' '.join(w[0] for w in good)
            f = name + '.wav'
            soundfile.write(os.path.join(d, f), clip, SR, subtype='PCM_16')
            meta.append({'file': f, 'text': spoken, 'seconds': round(len(clip) / SR, 2)})
            print('ref %-16s %5.2f s  %s' % (name, len(clip) / SR, spoken))
    json.dump(meta, open(meta_path, 'w', encoding='utf-8'), indent=1)
    return [(soundfile.read(os.path.join(d, m['file']), dtype='float32')[0], m['text']) for m in meta]


# voices cloned from a recording on disk (not from a mod's jar): boss -> (path, [(start s, end s, transcript)])
FILE_SOURCES = {
    # Paimon: Morgott, the Omen King (Elden Ring), the user's pick (2026-10-17); cut at the silences, the first line (misheard) left out
    'paimon': ('~/Downloads/Elden Ring - Morgott the Omen King - All Voice Lines.mp3', [
        (8.4, 13.4, 'The hands of the Fell Omen shall brook thee no quarter.'),
        (14.0, 22.3, 'I see thee, little Tarnished, smouldering with that wretched flame of ambition.'),
        (22.9, 35.4, 'Tremble now with fear, for the hands of the Fell Omen will soon be upon thee, to put out thy little flame.')]),
    # Azazel: White Mask Varre's lines (Elden Ring), the user's pick (2026-10-08); the repeated line at 14.7 s left out
    'azazel': ('~/Downloads/White Mask Varré Voice Lines Elden Ring.mp3', [
        (0.0, 11.3, 'Oh, yes, tarnished are we. Come to the lands between for the Elden Ring, hmm? Of course you have. No shame in it.'),
        (18.7, 31.8, 'You are maidenless, a bit player, fully divorced from the strength of runes. Yes, feel free to go off and die in a ditch somewhere.')]),
    # the Hadean Enforcer: Yura, hunter of Bloody Fingers (Elden Ring), the user's pick (2026-10-08, ~/Desktop/enforcer.mp3)
    'hadean': ('~/Desktop/enforcer.mp3', [
        (0.0, 7.44, "If it isn't Nerijus, the Bloody Finger. The end is nigh for you."),
        (19.22, 26.68, 'That alone deserves commendation. I am Yura, hunter of Bloody Fingers, Tarnished.')]),
    # Paimon, Azazel's closed hand: Morgott, the Omen King (Elden Ring), the user's pick (2026-10-17). Three clean stretches of speech, cut in the gaps Whisper
    # (Modal) found between his lines: 8.5-13.3, 14.0-22.3, 23.0-35.3 s.
    'paimon': ('~/Downloads/Elden Ring - Morgott the Omen King - All Voice Lines.mp3', [
        (8.45, 13.3, 'The hands of the Fel Omen shall brook thee no quarter.'),
        (14.0, 22.3, 'I see thee, little Tarnished, smoldering with that wretched flame of ambition.'),
        (23.0, 35.3, 'Tremble now with fear, for the hands of the Fel Omen will soon be upon thee, to put out thy little flame.')]),
    # the Possessed Paladin (Legendary Monsters): Brother Corhyn (Elden Ring), the user's pick (2026-10-13). The three cuts were
    # chosen mechanically from ffmpeg silencedetect gaps (n=-35dB): each begins and ends in the silence between Corhyn's lines,
    # so no word is clipped. Listen to them and hand-tune the bounds (and the transcripts) if a cut is not clean enough.
    'paladin': ('~/Downloads/Elden Ring - Brother Corhyn - All Voice Lines.mp3', [
        (5.0, 13.4, "I'm Corhyn, a man of the cloth. I teach incantations. The strength granted us by the two fingers."),
        (16.6, 23.0, 'So that one day, if a tarnished of the Round Table Hold should become Elden Lord.'),
        (32.4, 40.5, 'Do you still see it? The guidance of grace? You do? Wonderful news!')]),
}

# which reference lines the clone hears (a long prompt is slow on an 8 GB card and no better): boss -> indices in SOURCES
USE = {'helvar': [0, 2]}


def joined_reference(boss):
    """The reference lines strung together with a breath between them: one clip and its transcript."""
    refs = references(boss)
    if boss in USE:
        refs = [refs[i] for i in USE[boss] if i < len(refs)]
    gap = np.zeros(int(0.4 * SR), np.float32)
    parts, text = [], []
    for y, t in refs:
        parts += [y.astype(np.float32), gap]
        text.append(t.strip().rstrip('.') + '.')
    return np.concatenate(parts[:-1]), ' '.join(text)


_MODEL = None


def model():
    global _MODEL
    if _MODEL is None:
        import torch
        from qwen_tts import Qwen3TTSModel
        dtype = torch.float16 if os.environ.get('GROIDCINE_FP32') is None else torch.float32
        _MODEL = Qwen3TTSModel.from_pretrained(TTS_MODEL, device_map='cuda:0', dtype=dtype, attn_implementation='sdpa')
        print('loaded', TTS_MODEL, dtype, flush=True)
    return _MODEL


def _embedding(prompt):
    import torch
    items = prompt if isinstance(prompt, (list, tuple)) else [prompt]
    it = items[0]
    fields = it.items() if isinstance(it, dict) else ((n, getattr(it, n, None)) for n in dir(it) if not n.startswith('__'))
    for name, v in fields:
        if torch.is_tensor(v) and ('spk' in name or 'speaker' in name or 'xvec' in name or 'embed' in name):
            return v.detach().float().flatten().cpu()
    return None


def take_path(boss, line, k):
    return os.path.join(CACHE, boss, 'takes', '%s_%d.wav' % (line, k))


_STT = None


def _stt_init():
    global _STT
    from faster_whisper import WhisperModel
    _STT = WhisperModel('medium.en', device='cpu', compute_type='int8', cpu_threads=2)


def _stt_job(args):
    """In a CPU worker process: what Whisper hears in a take (path) -> (heard, mean word probability, least)."""
    path = args
    y, sr = soundfile.read(path, dtype='float32')
    import librosa
    y16 = librosa.resample(y, orig_sr=sr, target_sr=16000)
    segs, _ = _STT.transcribe(y16, word_timestamps=True, language='en', beam_size=5, vad_filter=False, condition_on_previous_text=False)
    words, text = [], []
    for s in segs:
        text.append(s.text)
        words += [w.probability for w in (s.words or [])]
    return ''.join(text).strip(), float(np.mean(words)) if words else 0.0, float(np.min(words)) if words else 0.0


def line_tokens(text):
    """How long the model may run for one line, from that line's own text: a generous speech rate over its words, plus a
    constant for every dot (the model holds a pause open in tokens, so a line of "..." needs far more room than its
    word count says). Sizing per line keeps a short line from being capped by the longest line beside it, and keeps a
    line of pauses from being stopped mid-word."""
    return int(30 * len(text.split()) + 12 * text.count('.') + 60)


def clone(boss, lines, takes, meta, save=None):
    """lines: [{'id', 'text', 'instruct', 'seed0', 'temperature'}]. Every take of every line is one job; jobs go to the GPU
    BATCH at a time across lines (the card does nothing but generate), and each batch's takes are transcribed by a pool of
    CPU processes (STT_WORKERS, Whisper medium.en int8) while the next batch generates; their speaker match is scored on
    the GPU between batches. Fills meta[id]['takes'] and writes the wavs."""
    import concurrent.futures as cf
    import torch
    import librosa
    m = model()
    ref, ref_text = joined_reference(boss)
    prompt = m.create_voice_clone_prompt(ref_audio=(ref, SR), ref_text=ref_text, x_vector_only_mode=False)
    ref_emb = _embedding(m.create_voice_clone_prompt(ref_audio=(ref, SR), x_vector_only_mode=True))
    os.makedirs(os.path.join(CACHE, boss, 'takes'), exist_ok=True)
    batch = int(os.environ.get('GROIDCINE_BATCH', '8'))
    workers = int(os.environ.get('STT_WORKERS', '6'))
    jobs = []
    for line in lines:
        meta.setdefault(line['id'], {'takes': []})
        for k in range(line.get('seed0', 0), line.get('seed0', 0) + takes):
            jobs.append((line, k))
    # long lines together, short lines together: less padding wasted in a batch
    jobs.sort(key=lambda j: len(j[0]['text']))
    pool = cf.ProcessPoolExecutor(max_workers=workers, initializer=_stt_init)
    pending = {}
    sims = {}

    def collect(block):
        for fut in [f for f in pending if block or f.done()]:
            line, k, secs = pending.pop(fut)
            heard, conf, minconf = fut.result()
            t = {'k': k, 'heard': heard, 'seconds': secs, 'sim': sims.get((line['id'], k)), 'conf': conf, 'minconf': minconf}
            info = meta[line['id']]
            info['takes'] = [x for x in info['takes'] if x['k'] != k] + [t]
            print('%-14s %2d %5.2fs sim %s conf %.2f | %s' % (line['id'], k, secs, t['sim'] and round(t['sim'], 3), conf, heard), flush=True)
        if save:
            save()

    for i in range(0, len(jobs), batch):
        chunk = jobs[i:i + batch]
        torch.manual_seed(1000 * i + 7)
        # every line asks for the tokens its own text needs (one budget from the longest line used to cap them all: the
        # short lines stopped early, and lines whose text carries long pauses, "...", got too few and ended mid-word).
        # The jobs are sorted by length, so the chunk runs in a few runs that ask for the same budget.
        runs, run, want = [], [], None
        for job in chunk:
            budget = line_tokens(job[0]['text'])
            if run and budget != want:
                runs.append((want, run))
                run = []
            want = budget
            run.append(job)
        if run:
            runs.append((want, run))
        for want, group in runs:
            gen = {'temperature': 0.9, 'max_new_tokens': want}
            if any(l.get('instruct') for l, _ in group):
                gen['instruct_ids'] = [m._tokenize_texts([m._build_instruct_text(l.get('instruct') or '')])[0] for l, _ in group]
            wavs, sr = m.generate_voice_clone(text=[l['text'] for l, _ in group], language=['English'] * len(group),
                                              voice_clone_prompt=prompt * len(group), **gen)
            for (line, k), w in zip(group, wavs):
                wav = np.nan_to_num(np.asarray(w, dtype=np.float32))
                if sr != SR:
                    wav = librosa.resample(wav, orig_sr=sr, target_sr=SR)
                path = take_path(boss, line['id'], k)
                soundfile.write(path, wav, SR, subtype='PCM_16')
                if ref_emb is not None and np.abs(wav).max() > 1e-4:
                    e = _embedding(m.create_voice_clone_prompt(ref_audio=(wav, SR), x_vector_only_mode=True))
                    if e is not None:
                        sims[(line['id'], k)] = float(torch.nn.functional.cosine_similarity(e, ref_emb, dim=0))
                pending[pool.submit(_stt_job, path)] = (line, k, round(len(wav) / SR, 2))
        print('batch %d/%d generated' % (i // batch + 1, (len(jobs) + batch - 1) // batch), flush=True)
        collect(False)
    collect(True)
    pool.shutdown()
    return meta


if __name__ == '__main__':
    # a quick check: the references, then one take of a test line
    boss = sys.argv[1] if len(sys.argv) > 1 else 'helvar'
    for y, t in references(boss):
        print(round(len(y) / SR, 2), t)
