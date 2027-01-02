#!/usr/bin/env python3
"""Draws the bead, medal and crucifix choices for "My Rosary" from the original Rosary art.

Writes rosary_hm_*, rosary_of_*, rosary_medal_* and rosary_cross_* WebP files into the folder given
as the first argument (normally shared/src/commonMain/composeResources/drawable).
"""
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageFilter

ART = Path(__file__).resolve().parent.parent / "shared/src/commonMain/composeResources/drawable"
OUT = Path(sys.argv[1])


def load(name):
    return np.asarray(Image.open(ART / f"{name}.webp").convert("RGBA"), float) / 255


def save(name, rgba):
    image = Image.fromarray((np.clip(rgba, 0, 1) * 255).round().astype("uint8"), "RGBA")
    image.save(OUT / f"{name}.webp", quality=82, method=6)


def smooth(a, b, x):
    t = np.clip((x - a) / (b - a), 0, 1)
    return t * t * (3 - 2 * t)


def noise(size, cells, seed):
    """Soft noise in 0..1 with [cells] = (columns, rows) blobs."""
    grid = np.random.default_rng(seed).random((cells[1], cells[0]))
    image = Image.fromarray((grid * 255).astype("uint8")).resize((size, size), Image.BICUBIC)
    return np.asarray(image, float) / 255


def porcelain(tint, source):
    """The painted flowers in another colour: white stays white, blue turns into [tint]."""
    art = load(source)
    r, b = art[..., 0], art[..., 2]
    blue = np.clip(b - r, 0, 1)
    out = art.copy()
    for i in range(3):
        out[..., i] = r + blue * tint[i]
    # The darkest outlines are see-through in the original; paint them in, so no background shows.
    h, w = r.shape
    y, x = np.mgrid[0:h, 0:w]
    seen = art[..., 3] > 0.5
    left, right = x[seen].min(), x[seen].max()
    top, bottom = y[seen].min(), y[seen].max()
    inside = ((x - (left + right) / 2) / ((right - left) / 2)) ** 2 + ((y - (top + bottom) / 2) / ((bottom - top) / 2)) ** 2
    body = 1 - smooth(0.93, 0.97, inside)
    a = art[..., 3:4]
    ink = np.array(tint) * 0.32 + 0.03
    out[..., :3] = np.where(body[..., None] > 0, out[..., :3] * a + ink * (1 - a), out[..., :3])
    out[..., 3] = np.maximum(art[..., 3], body)
    return out


def sphere(dark, mid, light, glass=0.0, grain=None, size=512):
    """A polished round bead lit from the upper left, with the thread hole on top."""
    axis = (np.arange(size) + 0.5) / size * 2 - 1
    x, y = np.meshgrid(axis, axis)
    x, y = x / 0.93, y / 0.93
    rr = np.sqrt(x * x + y * y)
    z = np.sqrt(np.clip(1 - rr * rr, 0, 1))
    lit = np.clip(-0.42 * x - 0.58 * y + 0.70 * z, 0, 1)
    shade = 0.16 + 0.84 * lit
    if grain is not None:
        shade = np.clip(shade * (0.80 + 0.40 * grain), 0, 1)
    dark, mid, light = (np.array(c, float) / 255 for c in (dark, mid, light))
    t = shade[..., None]
    col = np.where(t < 0.5, dark + (mid - dark) * t * 2, mid + (light - mid) * (t * 2 - 1))
    # Light passing through a stone gathers on the side away from the lamp.
    glow = np.exp(-(((x - 0.30) / 0.42) ** 2 + ((y - 0.42) / 0.30) ** 2)) * glass
    col = col + glow[..., None] * (light - col) * 0.85
    # Light from the surroundings along the lower rim.
    rim = smooth(0.82, 0.98, rr) * np.clip(0.5 * x + 0.8 * y, 0, 1) * 0.28
    col = col + rim[..., None] * (1 - col)
    spot = np.exp(-(((x + 0.34) / 0.17) ** 2 + ((y + 0.42) / 0.12) ** 2)) * 0.95
    col = col + spot[..., None] * (1 - col)
    hole = (x / 0.20) ** 2 + ((y + 0.88) / 0.075) ** 2
    col = col * (1 - 0.82 * (1 - smooth(0.7, 1.1, hole)))[..., None]
    lip = np.exp(-((np.sqrt(hole) - 1.25) / 0.14) ** 2) * 0.35
    col = col + lip[..., None] * (1 - col)
    alpha = 1 - smooth(0.985, 1.005, rr)
    rgba = np.dstack([col, alpha])
    image = Image.fromarray((np.clip(rgba, 0, 1) * 255).astype("uint8"), "RGBA")
    return np.asarray(image.resize((192, 192), Image.LANCZOS), float) / 255


def wood_grain(size=512):
    axis = np.linspace(-1, 1, size)
    x, y = np.meshgrid(axis, axis)
    bend = (noise(size, (4, 5), 3) - 0.5) * 0.9
    rings = 0.5 + 0.5 * np.sin((x * 1.0 + y * 0.25 + bend) * 24)
    fine = noise(size, (90, 9), 5)
    return np.clip(0.72 * rings + 0.28 * fine, 0, 1)


def cabochon(dark, mid, light, grain=None):
    """The large oval bead with another stone in its gold setting."""
    art = load("rosary_bead_of_01")
    rgb = art[..., :3]
    stone = smooth(0.02, 0.22, rgb[..., 2] - np.maximum(rgb[..., 0], rgb[..., 1]) * 0.95)
    # The lamp's reflection is white, so colour alone would leave it out; it lies inside the stone.
    h, w = stone.shape
    solid = Image.fromarray((stone * 255).astype("uint8")).filter(ImageFilter.MaxFilter(9)).filter(ImageFilter.MinFilter(9))
    stone = np.asarray(solid.filter(ImageFilter.GaussianBlur(0.8)), float) / 255
    dark, mid, light = (np.array(c, float) / 255 for c in (dark, mid, light))
    bright = np.clip(rgb[..., 2] * 0.62 + rgb[..., 1] * 1.1, 0, 1)
    if grain is not None:
        g = np.asarray(Image.fromarray((grain * 255).astype("uint8")).resize((w, h)), float) / 255
        bright = np.clip(bright * (0.8 + 0.4 * g), 0, 1)
    t = bright[..., None]
    col = np.where(t < 0.5, dark + (mid - dark) * t * 2, mid + (light - mid) * (t * 2 - 1))
    white = smooth(0.25, 0.7, np.minimum(rgb[..., 0], rgb[..., 1]))[..., None]
    col = col + white * (1 - col)
    out = art.copy()
    out[..., :3] = rgb * (1 - stone[..., None]) + col * stone[..., None]
    return out


def gold_to(source, curve):
    """Gold metal in another finish; white pearls and stones have no gold in them, so they stay."""
    art = load(source)
    r, g, b = art[..., 0], art[..., 1], art[..., 2]
    lum = 0.35 * r + 0.50 * g + 0.15 * b
    gold = smooth(0.03, 0.16, r - b)[..., None]
    metal = np.stack([np.interp(lum, (0, 0.5, 1), c) for c in curve], -1)
    out = art.copy()
    out[..., :3] = art[..., :3] * (1 - gold) + metal * gold
    return out


STONES = {
    # name: (shadow, body, light, how glassy)
    "pearl": ((150, 140, 132), (232, 224, 214), (255, 253, 248), 0.15),
    "olive_wood": ((58, 32, 14), (158, 102, 52), (226, 178, 112), 0.0),
    "ruby": ((52, 0, 10), (176, 12, 40), (255, 92, 108), 0.9),
    "emerald": ((0, 36, 22), (0, 124, 76), (88, 224, 158), 0.9),
    "amethyst": ((34, 10, 62), (116, 58, 172), (206, 160, 250), 0.9),
    "amber": ((88, 34, 0), (212, 122, 14), (255, 214, 104), 1.0),
    "onyx": ((4, 4, 8), (34, 34, 42), (122, 124, 138), 0.1),
}

if __name__ == "__main__":
    grain = wood_grain()
    for name, (dark, mid, light, glass) in STONES.items():
        g = grain if name == "olive_wood" else None
        save(f"rosary_hm_{name}", sphere(dark, mid, light, glass, g))
        save(f"rosary_of_{name}", cabochon(dark, mid, light, g))
    for name, tint in {"rose": (0.95, 0.12, 0.34), "green": (0.05, 0.62, 0.30)}.items():
        for n in (1, 2, 3):
            save(f"rosary_hm_{name}_{n}", porcelain(tint, f"rosary_bead_hm_0{n}"))
    silver = ((0, 138, 250), (0, 143, 252), (0, 152, 255))
    rose_gold = ((0, 190, 255), (0, 120, 226), (0, 104, 210))
    for name, curve in {"silver": silver, "rose_gold": rose_gold}.items():
        curve = [tuple(v / 255 for v in c) for c in curve]
        save(f"rosary_medal_{name}", gold_to("rosary_centerpiece_medal", curve))
        save(f"rosary_cross_{name}", gold_to("rosary_cross_pearl", curve))
