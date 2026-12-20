"""Backs the openwork of the verse-card borders' ornaments with the card's dark ink.

The card's background stops at each border's straight outer edge (VerseBorders in ShareCard.kt),
so holes in the crosses and medallions that stick out past it would otherwise show whatever is
behind the picture. Safe to run again: filled pixels stay as they are.
"""
import os
import numpy as np
from PIL import Image

DIR = os.path.join(os.path.dirname(__file__), "../shared/src/commonMain/composeResources/drawable")
INK = np.array([0x33, 0x26, 0x0F], float)
# Left, top, right, bottom: the same insets as VerseBorders in ShareCard.kt.
INSETS = {"gothic": (16, 36, 16, 35), "celtic": (30, 30, 30, 31), "baroque": (15, 17, 15, 21), "byzantine": (23, 28, 22, 27)}


def outside(clear):
    """Every clear pixel that can be reached from the picture's edge without crossing the border."""
    reached = np.zeros_like(clear)
    reached[0], reached[-1], reached[:, 0], reached[:, -1] = clear[0], clear[-1], clear[:, 0], clear[:, -1]
    while True:
        grown = reached.copy()
        grown[1:] |= reached[:-1]; grown[:-1] |= reached[1:]
        grown[:, 1:] |= reached[:, :-1]; grown[:, :-1] |= reached[:, 1:]
        grown &= clear
        if (grown == reached).all():
            return reached
        reached = grown


for name, (l, t, r, b) in INSETS.items():
    path = os.path.join(DIR, f"share_card_border_{name}.webp")
    px = np.array(Image.open(path).convert("RGBA")).astype(float)
    h, w = px.shape[:2]
    out = outside(px[..., 3] < 100)
    # Soft edge pixels touching the outside keep their transparency, or the outline turns jagged.
    near = out.copy()
    for _ in range(2):
        g = near.copy()
        g[1:] |= near[:-1]; g[:-1] |= near[1:]; g[:, 1:] |= near[:, :-1]; g[:, :-1] |= near[:, 1:]
        near = g
    fill = ~near
    fill[t:h - b, l:w - r] = False
    a = px[..., 3:4] / 255
    px[..., :3] = np.where(fill[..., None], px[..., :3] * a + INK * (1 - a), px[..., :3])
    px[..., 3] = np.where(fill, 255, px[..., 3])
    before = os.path.getsize(path)
    Image.fromarray(px.round().astype("uint8"), "RGBA").save(path, "WEBP", quality=82, method=6)
    print(name, int(fill.sum()), "pixels backed,", before, "->", os.path.getsize(path), "bytes")
