#!/usr/bin/env python3.11
"""The bosses' spoken lines.

Every line in LINES is voiced, processed into the boss's voice, and written as
  assets/groidcinematics/sounds/voice/<boss>/<line>.ogg     the take
  assets/groidcinematics/sounds.json                         event voice.<boss>.<line>
  assets/groidcinematics/lang/en_us.json                     cine.groidcinematics.<boss>.<line> (the subtitle)
  assets/groidcinematics/voice/<boss>.json                   each line's length in ticks and loudness per tick
The scenes lay their beats out from voice/<boss>.json (server and client alike), so a retaken line moves
everything after it: build, then the scene is in step with the new take.

Engines
  say    (now) a stock macOS voice, pitched and treated per boss. A stand-in: Ignis's own cloned voice
         replaces it once there is a reference recording of him.
  clone  (later) a cloned voice from a reference, through Papon's Modal pipeline; not wired yet.

  python3.11 tools/gen_voice.py                 every line
  python3.11 tools/gen_voice.py ignis           one boss
  python3.11 tools/gen_voice.py ignis intro_age one line
Needs macOS `say`, ffmpeg, numpy, soundfile, librosa, scipy.
"""
import json
import math
import os
import subprocess
import sys
import tempfile

import librosa
import numpy as np
import soundfile
from scipy import signal

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, 'src/main/resources/assets/groidcinematics')
SR = 44100

LINES = {
    'ignis': {
        # the Rekindling (the altar summon)
        'intro_ashes': 'Who dares stir the ashes of the fallen?',
        'intro_age': 'For an age, I have burned within these walls. And still... the flame hungers.',
        'intro_feed': 'Then let it feed... on you.',
        'intro_rise': 'Rise, challenger.',
        'intro_burn': 'Burn... with me!',
        # Soulfire (two thirds health)
        'soul_dimmed': 'You think my fire has dimmed?',
        'soul_behold': 'Behold. The flame of every soul I have claimed!',
        # No Quarter (one third health)
        'berserk_enough': 'Enough!',
        'berserk_cast': 'Shield, and honour. I cast them aside!',
        'berserk_burn': 'Now... burn!',
        # the Extinguished Fire (death)
        'death_quiet': 'The fire... at last... grows quiet.',
        'death_thanks': 'Thank you.',
    },
}

# How each boss sounds. say: the macOS voice and its rate (words a minute); pitch: semitones down;
# sub: the octave-below layer's gain; drive: saturation; room: reverb seconds and wet mix.
VOICES = {
    'ignis': dict(say='Daniel', rate=128, pitch=-5.0, sub=0.42, drive=2.2, room=(1.6, 0.22), air=0.05),
}


def speakable(text):
    # what TTS should read: ellipses become pauses
    return text.replace('...', ', , ').replace('…', ', , ')


def tts_say(text, voice, rate, out_wav):
    with tempfile.TemporaryDirectory() as tmp:
        aiff = os.path.join(tmp, 'line.aiff')
        subprocess.run(['say', '-v', voice, '-r', str(rate), '-o', aiff, speakable(text)], check=True)
        subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', aiff, '-ac', '1', '-ar', str(SR), out_wav], check=True)


def impulse(seconds, seed=7):
    """A stone hall: decaying noise, darker as it fades, with a few early reflections off the arena walls."""
    rng = np.random.default_rng(seed)
    n = int(seconds * SR)
    t = np.arange(n) / SR
    ir = rng.standard_normal(n) * np.exp(-t * 6.9 / seconds)
    b, a = signal.butter(2, 3200 / (SR / 2), 'low')
    ir = signal.lfilter(b, a, ir)
    for ms, g in ((23, 0.5), (41, 0.35), (67, 0.28), (97, 0.2)):
        i = int(ms / 1000 * SR)
        if i < n:
            ir[i] += g * 4
    return ir / np.max(np.abs(ir))


def treat(y, v):
    """The boss's voice from a plain take: lower, an octave beneath it, burnt at the edges, in a stone hall."""
    y = y / (np.max(np.abs(y)) + 1e-9)
    main = librosa.effects.pitch_shift(y, sr=SR, n_steps=v['pitch'])
    sub = librosa.effects.pitch_shift(y, sr=SR, n_steps=v['pitch'] - 12)
    voice = main + v['sub'] * sub
    # chest: a low shelf up, the thin top down
    b, a = signal.butter(2, 180 / (SR / 2), 'low')
    voice = voice + 0.5 * signal.lfilter(b, a, voice)
    b, a = signal.butter(2, 5200 / (SR / 2), 'low')
    voice = signal.lfilter(b, a, voice)
    # burnt: soft saturation, and a breath of crackle riding the voice's own loudness
    voice = np.tanh(voice * v['drive']) / np.tanh(v['drive'])
    env = np.abs(signal.hilbert(voice))
    b, a = signal.butter(1, 30 / (SR / 2), 'low')
    env = signal.lfilter(b, a, env)
    rng = np.random.default_rng(3)
    crackle = (rng.random(len(voice)) > 0.9985).astype(float) * rng.standard_normal(len(voice))
    b, a = signal.butter(2, [1500 / (SR / 2), 7000 / (SR / 2)], 'band')
    crackle = signal.lfilter(b, a, crackle)
    voice = voice + v['air'] * crackle * env * 6
    seconds, wet = v['room']
    tail = np.zeros(int(seconds * SR))
    dry = np.concatenate([voice, tail])
    rev = signal.fftconvolve(dry, impulse(seconds))[:len(dry)]
    rev = rev / (np.max(np.abs(rev)) + 1e-9) * np.max(np.abs(dry))
    out = (1 - wet) * dry + wet * rev
    return out / (np.max(np.abs(out)) + 1e-9) * 0.89, len(voice)


def envelope(y, speech_len):
    """Loudness per tick (50 ms) over the spoken part, as digits 0-9 of the line's own loudest."""
    hop = SR // 20
    n = int(math.ceil(speech_len / hop))
    rms = np.array([np.sqrt(np.mean(y[i * hop:(i + 1) * hop] ** 2) + 1e-12) for i in range(n)])
    rms = rms / (rms.max() + 1e-9)
    return ''.join(str(int(round(min(1.0, r) ** 0.8 * 9))) for r in rms)


def speech_ticks(y):
    """Ticks from the start to the last moment the voice is above a whisper (the reverb tail is not part of the line)."""
    hop = SR // 20
    n = len(y) // hop
    rms = np.array([np.sqrt(np.mean(y[i * hop:(i + 1) * hop] ** 2)) for i in range(n)])
    loud = np.where(rms > rms.max() * 0.06)[0]
    return int(loud[-1] + 1) if len(loud) else n


def read_json(path, default):
    if not os.path.exists(path):
        return default
    with open(path, encoding='utf-8') as f:
        return json.load(f)


def write_lines_json(path, d):
    # one key per line, sorted: diffs stay readable
    with open(path, 'w', encoding='utf-8') as f:
        f.write('{\n')
        items = sorted(d.items())
        for i, (k, v) in enumerate(items):
            f.write('  %s: %s%s\n' % (json.dumps(k), json.dumps(v, ensure_ascii=False), ',' if i + 1 < len(items) else ''))
        f.write('}\n')


def main():
    only_boss = sys.argv[1] if len(sys.argv) > 1 else None
    only_line = sys.argv[2] if len(sys.argv) > 2 else None
    sounds_path = os.path.join(ASSETS, 'sounds.json')
    lang_path = os.path.join(ASSETS, 'lang/en_us.json')
    sounds = read_json(sounds_path, {})
    lang = read_json(lang_path, {})
    os.makedirs(os.path.dirname(lang_path), exist_ok=True)
    for boss, lines in LINES.items():
        if only_boss and boss != only_boss:
            continue
        v = VOICES[boss]
        bank_path = os.path.join(ASSETS, 'voice', boss + '.json')
        os.makedirs(os.path.dirname(bank_path), exist_ok=True)
        bank = read_json(bank_path, {'lines': {}})
        out_dir = os.path.join(ASSETS, 'sounds/voice', boss)
        os.makedirs(out_dir, exist_ok=True)
        for line, text in lines.items():
            lang['cine.groidcinematics.%s.%s' % (boss, line)] = text
            sounds['voice.%s.%s' % (boss, line)] = {'sounds': [{'name': 'groidcinematics:voice/%s/%s' % (boss, line)}]}
            if only_line and line != only_line:
                continue
            with tempfile.TemporaryDirectory() as tmp:
                wav = os.path.join(tmp, 'take.wav')
                tts_say(text, v['say'], v['rate'], wav)
                y, _ = soundfile.read(wav)
            out, speech_len = treat(y, v)
            ticks = speech_ticks(out[:speech_len])
            bank['lines'][line] = {'ticks': ticks, 'env': envelope(out, ticks * (SR // 20))}
            soundfile.write(os.path.join(out_dir, line + '.ogg'), out.astype(np.float32), SR, format='OGG', subtype='VORBIS')
            print('%-6s %-16s %3d ticks  %s' % (boss, line, ticks, text))
        with open(bank_path, 'w', encoding='utf-8') as f:
            json.dump(bank, f, separators=(',', ':'), sort_keys=True)
    write_lines_json(sounds_path, sounds)
    write_lines_json(lang_path, lang)


if __name__ == '__main__':
    main()
