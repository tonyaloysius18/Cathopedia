# Exorcism: Major and Minor: image generation brief

**Status: all 2 images generated and bundled (14 December 2026).** PNG masters are in
`content/hub/catechism/`; quality-90 WebP files with preserved alpha are in `drawable/`.
See `../december-2026-assets/` for previews and validation.

Images for "Exorcism: Major and Minor" (`art.cat.exorcism`, Catechism hub, The
Creed section, after The Nine Choirs of Angels, added 2026-12-13). Each form is
a heading, then its picture, then a paragraph.

| # | Asset | Shows | Status |
| --- | --- | --- | --- |
| 1 | `cat_exorcism_minor.png` | The prayer of exorcism at a Baptism | generated |
| 2 | `cat_exorcism_major.png` | A priest praying the solemn rite | generated |

"Who Founded the Church?" (`art.cat.founded`) needs **no
new art**: it reuses `symbol_keys_of_peter`. "Mortal and Venial Sin"
(`art.cat.mortal_venial`) has no images.

## Tone: this matters more than usual

The article is sober and pastoral. It stresses that minor exorcism is an
ordinary prayer at every Baptism, and that illness must be ruled out before the
solemn rite. The pictures must carry the same tone:

- **Nothing frightening.** No demon, no shadow figure, no contorted or
  levitating person, no glowing eyes, no dark horror lighting. Nothing that
  belongs to a film poster.
- No person shown as possessed. Image 2 shows **only the priest**, praying.
- The light is **warm and calm**, as in the rest of the app.

## House style (both)

Match **`stigmata_pio.png`** and the **`cat_angel_*.png`** set: a warm,
classical painted illustration with soft golden light from the upper left.

- **Transparent background is required** (real alpha channel). No room.
- **Square 1:1, 1024×1024.**
- **No text, no labels, no watermark, no signature. No real, identifiable
  person.**

**Negative prompt (both):** `demon, devil, monster, horror, dark lighting,
shadow figure, possessed person, screaming, levitation, glowing eyes, blood,
smoke creature, text, letters, watermark, signature, background, cartoon,
flat vector, low detail`

---

### 1. `cat_exorcism_minor.png`

```
A Catholic priest in a white alb and white stole extends his right hand in blessing over
the head of a baby in a white baptismal gown, held by the mother; the father stands
beside her holding a lit baptismal candle. A stone baptismal font is in front of them.
Peaceful, joyful faces, warm golden light, warm classical painted illustration, figures
waist-up, on a transparent background. No text.
```

### 2. `cat_exorcism_major.png`

```
A grey-haired Catholic priest, waist-up, three-quarter view, in a white surplice over a
black cassock with a violet stole around his neck, holding a crucifix raised in his right
hand and an open red ritual book in his left, praying with a calm, steady, compassionate
expression, eyes on the book. A small silver holy water sprinkler hangs from his wrist.
Warm golden light from the upper left, warm classical painted illustration, on a
transparent background. Nothing frightening, no other figures. No text.
```
