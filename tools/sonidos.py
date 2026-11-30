"""
Genera los efectos de sonido de Sintonía (síntesis con numpy, OGG con ffmpeg) en app/src/main/res/raw.
Uso: python3 tools/sonidos.py
"""
import os, subprocess, tempfile
import numpy as np
from scipy.io import wavfile

SR = 44100
OUT = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "res", "raw")
os.makedirs(OUT, exist_ok=True)


def env(n, a=0.005, r=0.3):
    t = np.arange(n) / SR
    e = np.minimum(1, t / a) * np.exp(-t / r)
    return e


def bell(f, dur, r=0.35, amp=0.5):
    n = int(SR * dur); t = np.arange(n) / SR
    s = (np.sin(2 * np.pi * f * t) + 0.45 * np.sin(2 * np.pi * f * 2.01 * t) + 0.2 * np.sin(2 * np.pi * f * 3.02 * t))
    return amp * s * env(n, 0.004, r)


def mix(parts, total):
    out = np.zeros(int(SR * total))
    for start, sig in parts:
        i = int(SR * start); out[i:i + len(sig)] += sig[:len(out) - i]
    return out


def save(name, x):
    x = x / max(1e-9, np.max(np.abs(x))) * 0.85
    fade = int(SR * 0.02); x[-fade:] *= np.linspace(1, 0, fade)
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as f:
        wavfile.write(f.name, SR, (x * 32767).astype(np.int16))
        subprocess.run(["ffmpeg", "-v", "error", "-y", "-i", f.name, "-c:a", "libvorbis", "-q:a", "4",
                        os.path.join(OUT, name + ".ogg")], check=True)
    os.unlink(f.name)


rng = np.random.default_rng(7)

# Revelar: barrido de aire que sube
n = int(SR * 0.8); t = np.arange(n) / SR
noise = rng.standard_normal(n)
from scipy.signal import butter, sosfilt
w = np.zeros(n)
for k in range(8):
    seg = slice(k * n // 8, (k + 1) * n // 8)
    sos = butter(2, [300 + k * 350, 900 + k * 600], btype="band", fs=SR, output="sos")
    w[seg] = sosfilt(sos, noise)[seg]
save("s_revelar", w * np.sin(np.pi * t / t[-1]) ** 1.5)

# Diana (4 puntos): arpegio brillante
save("s_diana", mix([(0, bell(784, 0.9)), (0.09, bell(988, 0.9)), (0.18, bell(1175, 0.9)), (0.27, bell(1568, 1.2, 0.5))], 1.6))

# Puntos (2 o 3): dos notas
save("s_bien", mix([(0, bell(659, 0.7)), (0.12, bell(880, 0.9))], 1.1))

# Cero: dos notas que bajan, suaves
def soft(f, dur):
    n = int(SR * dur); t = np.arange(n) / SR
    return 0.6 * np.sin(2 * np.pi * f * t) * env(n, 0.01, 0.25)
save("s_cero", mix([(0, soft(330, 0.5)), (0.18, soft(247, 0.7))], 0.95))

# Bloquear: clic de perilla
n = int(SR * 0.08); t = np.arange(n) / SR
save("s_bloquear", (np.sin(2 * np.pi * 1800 * t) * np.exp(-t / 0.008) + 0.5 * rng.standard_normal(n) * np.exp(-t / 0.004)))

# Victoria: fanfarria corta
save("s_victoria", mix([(0, bell(523, 0.5)), (0.15, bell(659, 0.5)), (0.3, bell(784, 0.5)),
                        (0.48, bell(1047, 1.4, 0.6)), (0.48, bell(659, 1.4, 0.6, 0.3))], 2.2))
print("listo")
