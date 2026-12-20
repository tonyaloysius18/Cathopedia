#!/usr/bin/env python3
"""Cuts the app logo into the pieces the startup animation moves (files/startup/*.webp).

Every piece keeps the full logo frame, so drawing them all at the same place rebuilds the logo.
wordmark.webp is the original lettering, lifted from the first startup video, with a cross of nails for
its T, and is not rebuilt here. Coordinates are in a 1000-wide view of
cathopedia_app_logo_transparent.webp.

    python3 tools/build_startup_art.py [preview-dir]
"""
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ROOT = Path(__file__).resolve().parent.parent / "shared/src/commonMain/composeResources"
OUT = ROOT / "files/startup"
SIZE = 1000

CHALICE = [(380, 399), (500, 396), (618, 399), (616, 432), (600, 490), (560, 538), (530, 548), (530, 562), (548, 572),
           (546, 596), (524, 606), (524, 640), (540, 655), (540, 682), (524, 692), (524, 730), (514, 772), (496, 776),
           (482, 730), (482, 692), (464, 682), (464, 655), (480, 640), (480, 606), (454, 596), (452, 572), (472, 562),
           (472, 548), (440, 538), (402, 490), (386, 432)]
BOOK = [(205, 785), (222, 745), (318, 612), (350, 600), (420, 602), (478, 630), (500, 690), (524, 630), (582, 602), (650, 600),
        (686, 618), (760, 735), (795, 785), (640, 790), (550, 800), (440, 800), (438, 835), (392, 835), (392, 785)]
MARY = [(158, 305), (185, 240), (190, 160), (390, 130), (392, 250), (384, 320), (402, 402), (404, 490), (440, 538), (474, 548),
        (474, 604), (420, 602), (350, 600), (318, 612), (262, 692), (236, 676), (232, 600), (190, 560), (160, 590), (128, 520),
        (138, 470), (132, 400)]
DOME = [(745, 212), (755, 212), (775, 285), (822, 340), (830, 365), (845, 350), (862, 385), (862, 530), (822, 560),
        (795, 624), (740, 632), (686, 618), (650, 600), (582, 602), (548, 606), (548, 560), (560, 538),
        (600, 490), (614, 440), (622, 400), (640, 375), (664, 420), (676, 350), (722, 290)]
RAYS = [(385, 395), (385, 250), (392, 200), (392, 130), (420, 85), (492, 115), (492, 60), (508, 60), (508, 115), (580, 85),
        (660, 120), (735, 178), (735, 215), (700, 285), (664, 345), (664, 385), (618, 399), (500, 396)]


def mask(size, polygon=None, circle=None, scale=1.0, feather=1.2):
    m = Image.new("L", size, 0)
    d = ImageDraw.Draw(m)
    if polygon:
        d.polygon([(x * scale, y * scale) for x, y in polygon], fill=255)
    if circle:
        x, y, r = (v * scale for v in circle)
        d.ellipse((x - r, y - r, x + r, y + r), fill=255)
    return np.asarray(m.filter(ImageFilter.GaussianBlur(feather)), dtype=float) / 255


def mended_book(rgba, book, chalice):
    """The open pages carried on behind the chalice, for the moment before it arrives."""
    out = rgba.copy()
    out[..., 3] *= book
    for y in range(600, 790):
        solid = np.where(out[y, :, 3] > 200)[0]
        left, right = solid[solid < 500], solid[solid > 500]
        if not len(left) or not len(right):
            continue
        a, b = left.max() - 2, right.min() + 2
        x = np.arange(a, b + 1)
        k = ((x - a) / (b - a))[:, None]
        fill = out[y, a] * (1 - k) + out[y, b] * k
        fill[:, :3] *= 1 - 0.45 * np.exp(-((x - 500) / 9.0) ** 2)[:, None]  # the fold
        out[y, a : b + 1] = fill
    return out


def whole_host(rgba, host):
    """The Host with the rays that Our Lady covers, mirrored from the other side; she is drawn over them."""
    out = rgba.copy()
    out[..., 3] *= host
    flipped = np.zeros_like(out)
    flipped[:, 1:] = out[:, :0:-1]
    covered = np.clip((400 - np.arange(out.shape[1])) / 12, 0, 1)[None, :, None]
    return out * (1 - covered) + flipped * covered


def main():
    src = Image.open(ROOT / "drawable/cathopedia_app_logo_transparent.webp").convert("RGBA")
    logo = src.resize((SIZE, round(SIZE * src.height / src.width)), Image.LANCZOS)
    rgba = np.asarray(logo, dtype=float)
    size, s = logo.size, 1.0

    chalice = mask(size, CHALICE, scale=s)
    book = mask(size, BOOK, scale=s) * (1 - chalice)
    host = np.maximum(mask(size, RAYS, scale=s), mask(size, circle=(500, 298, 118), scale=s)) * (1 - chalice)
    mary = np.maximum(mask(size, MARY, scale=s), mask(size, circle=(283, 190, 107), scale=s))
    mary *= (1 - chalice) * (1 - book) * (1 - mask(size, circle=(500, 298, 117), scale=s))
    host *= 1 - mary
    # Without the laurel leaves that lie over her mantle.
    r, g, b = rgba[..., 0], rgba[..., 1], rgba[..., 2]
    y, x = np.mgrid[0 : size[1], 0 : size[0]]
    leaves = ((r - b > 35) & (y > 525) & (x < 272)).astype("uint8") * 255
    leaves = np.asarray(Image.fromarray(leaves).filter(ImageFilter.MaxFilter(7)).filter(ImageFilter.GaussianBlur(1.5)), dtype=float)
    mary *= 1 - leaves / 255
    dome = mask(size, DOME, scale=s) * (1 - chalice) * (1 - book) * (1 - host)
    # Leave out the scraps between the other pieces; the whole logo fades in at the end and has them.
    inside = mask(size, circle=(500, 452, 335), scale=s)
    ring = np.clip(1 - chalice - book - host - mary - dome, 0, 1) * (1 - inside)

    OUT.mkdir(parents=True, exist_ok=True)
    preview = Path(sys.argv[1]) if len(sys.argv) > 1 else None
    pieces = {"ring": ring, "mary": mary, "dome": dome, "host": host, "chalice": chalice, "book": book, "logo": 1}
    for name, m in pieces.items():
        if name == "book":
            out = mended_book(rgba, m, chalice)
        elif name == "host":
            out = whole_host(rgba, m)
        else:
            out = rgba.copy()
            out[..., 3] *= m
        img = Image.fromarray(out.round().astype("uint8"), "RGBA")
        img.save(OUT / f"{name}.webp", quality=82, alpha_quality=90, method=6)
        if preview:
            img.save(preview / f"{name}.png")


if __name__ == "__main__":
    main()
