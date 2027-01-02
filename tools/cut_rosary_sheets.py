#!/usr/bin/env python3
"""Cuts the "My Rosary" sheets into single sprites for the app.

Usage: cut_rosary_sheets.py <folder with the sheet PNGs> <drawable folder>
The sheets come from docs/image-prompts/rosary/my-rosary-image-prompts.md: six objects in three
columns and two rows on a transparent background, named after the heading of their prompt. The
chains are six strips that run from edge to edge.
"""
import sys
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

import numpy as np
from PIL import Image

# sheet -> (file prefix, sprite width and height, share of the sprite the art fills, names in reading order; - leaves one out)
SHEETS = {
    "hail-mary-1": ("rosary_hm", (256, 256), 0.94, "lapis turquoise rose_quartz tiger_eye malachite crystal"),
    "hail-mary-2": ("rosary_hm", (256, 256), 0.94, "murano cloisonne rosewood silver_filigree gold_filigree cord"),
    "our-father-1": ("rosary_of", (384, 384), 0.94, "lapis turquoise rose_quartz tiger_eye malachite crystal"),
    "our-father-2": ("rosary_of", (384, 384), 0.94, "murano cloisonne rosewood silver_filigree gold_filigree cord"),
    "crucifixes-1": ("rosary_cross", (384, 512), 0.94, "benedict san_damiano tau celtic saint_thomas byzantine"),
    "crucifixes-2": ("rosary_cross", (384, 512), 0.94, "- baroque silver_filigree ebony jerusalem mother_of_pearl"),
    "olive-wood-crucifix": ("rosary_cross", (384, 512), 0.94, "olive_wood"),
    "medals-1": ("rosary_medal", (512, 512), 0.94, "sacred_heart immaculate_heart guadalupe fatima lourdes saint_joseph"),
    "medals-2": ("rosary_medal", (512, 512), 0.94, "mount_carmel perpetual_help czestochowa velankanni holy_family saint_michael"),
    "medals-3": ("rosary_medal", (512, 512), 0.94, "eucharist holy_spirit infant_of_prague saint_anthony saint_francis saint_therese"),
    "benedict": ("rosary_medal", (512, 512), 0.94, "benedict"),
}

CHAINS = "gold_links figure_eight bronze black brown_cord blue_cord"
CHAIN_HEIGHT = 48


def split(empty, near):
    """The middle of the widest empty stretch whose centre lies near the expected cut."""
    best = None
    start = None
    for i, e in enumerate(list(empty) + [False]):
        if e and start is None:
            start = i
        elif not e and start is not None:
            middle = (start + i) // 2
            if abs(middle - near) < len(empty) * 0.09 and (best is None or i - start > best[0]):
                best = (i - start, middle)
            start = None
    if best is None:
        raise SystemExit(f"no gap near {near}: the objects touch")
    return best[1]


def cells(alpha, count):
    """Boxes (left, top, right, bottom) of the objects, in reading order."""
    h, w = alpha.shape
    if count == 1:
        return [(0, 0, w, h)]
    seen = alpha > 24
    row = split(~seen.any(axis=1), h // 2)
    out = []
    for top, bottom in ((0, row), (row, h)):
        columns = ~seen[top:bottom].any(axis=0)
        a, b = split(columns, w // 3), split(columns, 2 * w // 3)
        out += [(0, top, a, bottom), (a, top, b, bottom), (b, top, w, bottom)]
    return out


def sprites(source):
    """Every sprite as (file name, image)."""
    for sheet, (prefix, size, fill, names) in SHEETS.items():
        path = source / f"{sheet}.png"
        if not path.exists():
            print("missing", path.name)
            continue
        image = Image.open(path).convert("RGBA")
        names = names.split()
        for name, box in zip(names, cells(np.asarray(image)[..., 3], len(names))):
            if name == "-":
                continue
            cell = image.crop(box)
            # Faint specks around an object must not decide how large it is drawn.
            solid = cell.getchannel("A").point(lambda a: 255 if a > 40 else 0).getbbox()
            art = cell.crop(solid)
            scale = min(size[0] * fill / art.width, size[1] * fill / art.height)
            art = art.resize((round(art.width * scale), round(art.height * scale)), Image.LANCZOS)
            sprite = Image.new("RGBA", size, (0, 0, 0, 0))
            sprite.paste(art, ((size[0] - art.width) // 2, (size[1] - art.height) // 2))
            yield f"{prefix}_{name}", sprite


def chains(source):
    path = source / "chains.png"
    if not path.exists():
        print("missing", path.name)
        return
    image = Image.open(path).convert("RGBA")
    rows = (np.asarray(image)[..., 3] > 40).mean(axis=1) > 0.2
    edges = np.flatnonzero(np.diff(np.concatenate(([0], rows.astype(int), [0]))))
    strips = [(top, bottom) for top, bottom in zip(edges[::2], edges[1::2]) if bottom - top > 12]
    names = CHAINS.split()
    if len(strips) != len(names):
        raise SystemExit(f"{len(strips)} chains found, {len(names)} expected")
    for name, (top, bottom) in zip(names, strips):
        # A few pixels are left off each end, where the links may fade out.
        art = image.crop((6, top - 2, image.width - 6, bottom + 2))
        yield f"rosary_chain_{name}", art.resize((round(art.width * CHAIN_HEIGHT / art.height), CHAIN_HEIGHT), Image.LANCZOS)


def main(source, target):
    def save(item):
        item[1].save(target / f"{item[0]}.webp", quality=82, method=4)

    with ThreadPoolExecutor(4) as pool:
        list(pool.map(save, [*sprites(source), *chains(source)]))


main(Path(sys.argv[1]), Path(sys.argv[2]))
