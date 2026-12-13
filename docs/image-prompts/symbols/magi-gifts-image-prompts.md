# Gifts of the Magi: image generation brief

**Status: all 3 images generated and bundled (14 December 2026).** PNG masters are in
`content/hub/symbols/`; quality-90 WebP files with preserved alpha are in `drawable/`.
See `../december-2026-assets/` for previews and validation.

Images for "Gold, Frankincense and Myrrh" (`art.symbols.magi_gifts`, Sacred
Symbols hub, new section 15 "Gifts of the Magi", added 2026-12-13). The article
uses the **symbol-card layout**: each gift is a card with its name, a short text
and the image shown **small, to one side**. So each needs a clear, strong
silhouette that reads at thumbnail size.

| # | Asset | Gift | Status |
| --- | --- | --- | --- |
| 1 | `symbol_magi_gold.png` | Gold, for a King | generated |
| 2 | `symbol_magi_frankincense.png` | Frankincense, for God | generated |
| 3 | `symbol_magi_myrrh.png` | Myrrh, for his burial | generated |

The Magi themselves are already in the app (`char_magi.png`, Biblical
Characters). These three show **only the gifts**, as objects, with no people.

## House style (all three)

Match the existing **`symbol_*.png`** set, for example `symbol_keys_of_peter.png`
and `symbol_advent_wreath.png`: a single sacred object drawn as a realistic,
devotional illustration with warm golden light from the upper left.

- **Transparent background is required** (real alpha channel). No table, no
  cloth, no stable, no star.
- **Square 1:1, 1024×1024**, object centred, filling about 80% of the frame.
- Each gift sits in **its own, clearly different vessel**, so the three never
  look alike at thumbnail size: an open **chest** (gold), a **censer with smoke**
  (frankincense), a tall narrow **alabaster jar** (myrrh).
- **No people, no hands. No text, no labels, no watermark, no signature.**

**Negative prompt (all):** `text, letters, labels, watermark, signature, people,
hands, background, table, cloth, star, stable, cartoon, flat vector, low detail,
coins with modern markings`

---

### 1. `symbol_magi_gold.png`

```
A small ornate wooden treasure chest with gilded bronze corners, its lid open, filled with
gleaming gold: rough gold nuggets, a few plain ancient gold coins and a gold cup, with a
small royal crown resting on top. Realistic devotional illustration, warm golden light
from the upper left, centred on a transparent background. No people, no text.
```

### 2. `symbol_magi_frankincense.png`

```
An ornate golden thurible-style incense burner on three small feet, with a pierced domed
lid, white fragrant smoke rising from it in soft curls towards the top of the frame, and
a few pale golden-white grains of frankincense resin scattered at its base. Realistic
devotional illustration, warm golden light from the upper left, centred on a transparent
background. No people, no text.
```

### 3. `symbol_magi_myrrh.png`

```
A tall, narrow alabaster ointment jar with a sealed stopper, on its side a small
amber-red lump of myrrh resin and a few dark red resin tears, with a folded strip of
white linen burial cloth draped beside the jar. Muted, solemn colours, realistic
devotional illustration, warm golden light from the upper left, centred on a transparent
background. No people, no text.
```
