# The Colours of the Fascia: image generation brief

**Status: all 5 images generated and bundled (14 December 2026).** PNG masters are in
`content/hub/holy_see/`; quality-90 WebP files with preserved alpha are in `drawable/`.
See `../december-2026-assets/` for previews and validation.

Images for "The Colours of the Fascia" (`art.holy_see.fascia`, Holy See hub,
section "Honorary Titles", 3rd article, added 2026-12-13). Each rank is a
heading, then its picture, then a paragraph.

| # | Asset | Rank | Status |
| --- | --- | --- | --- |
| 1 | `fascia_black.png` | Priest: black fascia, black cassock | generated |
| 2 | `fascia_violet_monsignor.png` | Monsignor: violet fascia, black cassock with violet piping | generated |
| 3 | `fascia_violet_bishop.png` | Bishop: violet fascia, amaranth piping, violet zucchetto, pectoral cross | generated |
| 4 | `fascia_scarlet.png` | Cardinal: scarlet fascia and cassock | generated |
| 5 | `fascia_white.png` | Pope: white fascia and cassock | generated |

## A correction to the source post

The Instagram infographic gave monsignors a **magenta** fascia and bishops a
**violet** one. Under the 1969 instruction *Ut sive sollicite*, **both wear
violet**. The article says so and explains why photographs make the violet look
magenta. The images must therefore **not** tell monsignor and bishop apart by
the sash colour, only by the details below:

- **Monsignor (2):** black cassock with **violet** piping and buttons, violet
  fascia, **no zucchetto**, **no pectoral cross**.
- **Bishop (3):** black cassock with **amaranth red** piping and buttons, violet
  fascia, **violet zucchetto**, **pectoral cross** on a green-and-gold cord or chain.

## House style (all five)

Match **`cardinal_office_dean.png`** and the **`diocese_position_*.png`** set: a
realistic painted portrait, like a classical oil portrait, with soft warm light
from the upper left and fine detail in the fabric.

- **Transparent background is required** (real alpha channel). No room, no
  landscape.
- **Square 1:1, 1024×1024.** Unlike the other portrait sets, frame the figure
  **from the chest down to the knees**, in three-quarter view, so the **sash is
  the centre of the image**. The face may be cropped at the chin, or shown small;
  either way **no recognisable real person**, never a particular Pope or cardinal.
- The fascia is a **broad silk sash** around the waist, tied on the **left
  side**, with **two wide ends with fringes** hanging down to about the knee.
- **No text, no labels, no watermark, no signature.**
- All five at the **same scale and pose**, so they compare side by side.

**Negative prompt (all):** `text, letters, labels, watermark, signature,
background, room, chasuble, mitre, stole, magenta, pink, cartoon, flat vector,
low detail, recognisable real person`

---

### 1. `fascia_black.png`

```
Close portrait of a Catholic priest from chest to knees, three-quarter view, on a
transparent background, realistic classical oil-painting style, soft warm light from the
upper left. He wears a plain black cassock with a row of small black buttons and a white
Roman collar just visible at the top, and a broad black silk fascia (sash) around his
waist, tied on his left side, with two wide fringed ends hanging down to the knee. Hands
lightly clasped holding a black rosary. No text, no background.
```

### 2. `fascia_violet_monsignor.png`

```
Close portrait of a Catholic monsignor from chest to knees, three-quarter view, on a
transparent background, realistic classical oil-painting style, soft warm light from the
upper left. He wears a black cassock with violet piping along the edges and a row of
small violet buttons, and a broad violet silk fascia (sash) around his waist, tied on his
left side, with two wide fringed ends hanging down to the knee. No pectoral cross, no
skullcap. True violet, not pink. No text, no background.
```

### 3. `fascia_violet_bishop.png`

```
Close portrait of a Catholic bishop from chest to knees, three-quarter view, on a
transparent background, realistic classical oil-painting style, soft warm light from the
upper left. He wears a black cassock with amaranth-red piping and a row of small
amaranth-red buttons, a broad violet silk fascia (sash) tied on his left side with two
wide fringed ends hanging down to the knee, and a gold pectoral cross on a green and gold
cord on his chest. A violet zucchetto is just visible at the top edge. True violet, not
pink. No text, no background.
```

### 4. `fascia_scarlet.png`

```
Close portrait of a Catholic cardinal from chest to knees, three-quarter view, on a
transparent background, realistic classical oil-painting style, soft warm light from the
upper left. He wears a scarlet-red cassock with scarlet buttons, a broad scarlet watered
silk fascia (sash) tied on his left side with two wide fringed ends hanging down to the
knee, and a gold pectoral cross on a red and gold cord. No text, no background.
```

### 5. `fascia_white.png`

```
Close portrait of the Pope's choir dress from chest to knees, three-quarter view, on a
transparent background, realistic classical oil-painting style, soft warm light from the
upper left. A white cassock with a short white shoulder cape (pellegrina), a broad white
watered silk fascia (sash) tied on the left side, its two wide fringed ends embroidered
in gold with a generic papal emblem of crossed gold and silver keys, and a simple gold
pectoral cross on a gold cord. The face is out of frame. No text, no real coat of arms,
no background.
```
