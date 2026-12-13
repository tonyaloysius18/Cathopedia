# Liturgical-colour icon set: image prompts

Every icon in the app is a **gilded medallion**: a deep green enamel disc inside a
polished gold rim, with the symbol raised in gold. The app already changes its
background with the day's liturgical colour. This brief makes the same **53
medallions** in five more colours, so the icons can follow the day as well.

| Theme | When | App accent (LiturgicalTint.kt) |
|---|---|---|
| Green (exists) | Ordinary Time | `#084C12` |
| **Violet** | Advent, Lent | `#520658` |
| **Pink (rose)** | Gaudete and Laetare Sundays | `#E15661` |
| **Red** | Passion, Pentecost, apostles, martyrs | `#A2060B` |
| **White** | Christmas, Easter, Our Lord, Our Lady, saints who were not martyrs | `#E0D8D0` |
| **Gold** | The most solemn days (may replace white) | `#D18D1D` |

5 colours × 53 icons = **265 images**.

---

> **Done by script (2026-11-29):** all 265 were made with
> `python3 tools/recolor_theme_icons.py` (it remaps only the green enamel; gold and
> painted figures are kept). The palettes there are the tuned versions of section 3.
> Use the prompts below only to redo an icon by hand or to add a new one.

## 1. Best method: recolour the existing green file

Upload the green original and ask the image model to **edit** it, not to draw a new
one. The shape, gold work, lighting and framing stay identical, so the set stays
consistent and the icons line up in the app. Use this prompt with each green file:

> Edit this image. Recolour ONLY the green enamel background of the medallion to
> **{FIELD}**. Keep everything else exactly the same: the same symbol, the same
> polished gold rim and gold relief, the same composition, size, position, lighting,
> highlights and reflections. {GOLD_NOTE} Keep the background outside the circle fully
> transparent. Do not add or remove any detail, text or ornament. Square image,
> 1254 × 1254 px, PNG with alpha.

Fill in `{FIELD}` and `{GOLD_NOTE}` from the palette for that colour (section 3).

## 2. If you must generate from scratch

Use this master prompt, followed by the icon's subject line from section 4:

> A premium Catholic app icon: a perfectly round medallion seen straight on, filling
> the square frame with a small margin. A thick, polished, high-relief **gold** rim
> with a bright specular highlight on the upper left and a soft inner bevel. Inside,
> a smooth glossy enamel disc in **{FIELD}**, slightly darker at the edges and gently
> lighter near the centre, like vitreous enamel. In the centre, the subject is
> sculpted in raised, polished gold with crisp edges and warm reflections. {GOLD_NOTE}
> Elegant, reverent, symmetric, high detail, consistent lighting from the upper left.
> Transparent background outside the circle, no drop shadow on the background,
> no text unless stated. 1254 × 1254 px.
>
> **Subject:** {SUBJECT}

**Negative prompt / avoid:** flat vector, cartoon, outline icon, thin rim, matte
plastic, gradient background, square tile, drop shadow outside the circle, extra
text or letters, watermark, signature, photograph, people's faces in close-up,
off-centre subject, cropped rim.

---

## 3. Colour palettes (balanced for gold relief)

The gold rim and gold symbols are **the same in every colour**; only the enamel
changes. Each field is dark or saturated enough for the gold to stand out, the way
it does on the green.

### Violet (Advent, Lent)
- **{FIELD}:** deep royal violet enamel, `#2E0838` at the edges to `#4A1458` at the
  centre, a cool purple with a hint of blue, like a bishop's Advent chasuble.
- **{GOLD_NOTE}:** "Keep the gold warm and bright so it glows against the violet."

### Pink / Rose (Gaudete, Laetare)
- **{FIELD}:** rich dusty-rose enamel, `#6E2238` at the edges to `#A8475E` at the
  centre: a deep rose-madder, not baby pink and not red.
- **{GOLD_NOTE}:** "Use a slightly paler, champagne-toned gold with fine dark
  outlines, so it stays legible on the rose."
- If the result looks too red, ask for "more pink, a soft rose like a Gaudete
  vestment".

### Red (martyrs, Pentecost, Passion)
- **{FIELD}:** deep cardinal crimson enamel, `#4A0509` at the edges to `#7A0F14` at
  the centre: a dark blood-red with no orange in it.
- **{GOLD_NOTE}:** "Keep the gold rich and yellow, not orange, so it separates from
  the red."

### White (Christmas, Easter, feasts)
- **{FIELD}:** ivory-pearl enamel, `#E8E0D0` at the edges to `#FBF7EE` at the
  centre, with a soft mother-of-pearl sheen. Warm white, never grey or pure white.
- **{GOLD_NOTE}:** "Use a deeper, antique gold with clear darker-gold outlines and
  shading, so the symbol stays crisp on the light enamel."
- **Check:** the app shows white icons on a light background. The rim must keep
  its dark gold edge so the circle does not disappear.

### Gold (the most solemn days)
- **{FIELD}:** dark burnished amber enamel, `#3A2306` at the edges to `#6B4510` at
  the centre, like old bronze or dark honey under glass. It must stay darker than
  the gold so the two never merge.
- **{GOLD_NOTE}:** "Make the rim and relief a brighter, lighter yellow gold with
  cream highlights, so they shine clearly above the amber enamel."

---

## 4. The 53 icons

Save each result as **`<name>_<colour>.webp`**, for example `nav_home_violet.webp`,
`07_red.webp`, `ic_about_white.webp`. The colours are `violet`, `rose`, `red`,
`white` and `gold`. The green originals keep their current names.

### Numbers (15): section numbers on article pages
All the same design; only the number changes.

| File | Subject |
|---|---|
| `01` … `15` | The two-digit number "**NN**" (01, 02 … 15) in large, bold, serif, raised gold numerals in the centre. Below and around them, a gold laurel wreath curving up both sides; a small gold Latin cross with rays at the top. |

Write the number exactly as two digits, for example "**07**", and check that the
model spelled it correctly.

### Bottom bar (5)
| File | Subject |
|---|---|
| `nav_home` | A small gold church with a cross on its roof and an arched door, with two small four-pointed sparkles beside it. |
| `nav_explore` | A gold compass rose, an eight-pointed star with a small round centre. |
| `nav_prayers` | A gold rosary hanging in a loop, with its crucifix at the bottom. |
| `nav_search` | A gold magnifying glass with a short handle pointing down to the right, a small cross mark at the handle's end. |
| `nav_settings` | A gold cog wheel with a small cross inside its centre. |

### Settings (7)
| File | Subject |
|---|---|
| `ic_about` | A bold gold lowercase "i" (information sign). |
| `ic_appearance` | A gold painter's palette with five paint wells. |
| `ic_check` | A gold tick mark inside a gold ring, with short rays on both sides. |
| `ic_feedback` | A gold speech bubble with a quill pen writing in it, five small stars below and short rays around. |
| `ic_language` | A gold globe with lines of latitude and longitude. |
| `ic_notification` | A gold church bell with a small cross on it and sound arcs on both sides. |
| `ic_saved` | A gold bookmark ribbon with a notched bottom. |
| `ic_profile` | A gold bust of a person (round head, rounded shoulders) with a small gold Latin cross on the chest, and a fine halo ring behind the head. Added 2026-12-13, see below. |

#### `ic_profile` (My Profile row): ready-to-paste prompt

Generate only the **green** original; the five theme colours come from the script.
Attach `ic_language.webp` and `ic_saved.webp` as style references if the model allows.

> A premium Catholic app icon: a perfectly round medallion seen straight on, filling
> the square frame with a small even margin. A thick, polished, high-relief **gold**
> rim with a bright specular highlight on the upper left and a soft inner bevel.
> Inside, a smooth glossy enamel disc in **deep emerald green, `#002013` at the edges
> to `#0B3A2A` at the centre**, slightly darker at the edges and gently lighter near the
> centre, like vitreous enamel. In the centre, sculpted in raised polished gold with
> crisp edges and warm reflections: **a simple, faceless bust of a person, a round
> head above rounded shoulders, like a classic profile/user symbol, with a small gold
> Latin cross on the chest and a thin gold halo ring behind the head.** The figure fills
> about half the disc, centred, with clear green enamel all around it. Bright warm gold
> (`#FCB61A` highlights). Elegant, reverent, symmetric, high detail, consistent
> lighting from the upper left, matching a set of gilded medallion icons. Transparent
> background outside the circle, no drop shadow on the background, no text.
> Square, 1254 × 1254 px, PNG with alpha.

**Avoid:** a face, eyes or a mouth; a realistic portrait; a saint's painting; a phone
or ID card; any green on the figure itself (the recolour script would tint it);
flat vector, outline icon, thin rim, cropped rim, extra text.

Save it as `shared/src/commonMain/composeResources/drawable/ic_profile.webp` (WebP q82),
then run `python3 tools/recolor_theme_icons.py --only ic_profile`.

### Explore hubs and Mass (17)
| File | Subject |
|---|---|
| `bible_icon` | An open gold Bible with a red ribbon marker, a radiant cross above it and olive branches below. (The Bible tab in the bottom bar uses this one.) |
| `apostles_icon` | A tall gold Latin cross with trefoil (budded) ends. |
| `biblical_characters_icon` | A painted group of Old Testament figures (Moses holding the tablets, King David with a harp, a prophet and a woman) above an open book, in warm colours with gold. |
| `catechism_icon` | A green leather book titled "CATECHISM" with a gold cross on the cover, beside a lit candle, with laurel branches. |
| `churches_shrines_icon` | A gold outline of a church with a bell tower and cross, arched windows and door. |
| `eucharistic_miracles_icon` | A gold monstrance with a radiant sunburst and a white Host. |
| `holy_mass_icon` | A painted altar scene: a priest elevating the Host above a gold chalice, candles and lilies around, warm light. |
| `holy_see_icon` | The crossed keys of Saint Peter in gold and silver with a gold cord. |
| `liturgical_feasts_icon` | A gold chalice with a Host above it, inside a circle of light rays. |
| `liturgical_vestments_icon` | A cream-and-gold chasuble with a cross, beside a bishop's mitre and a crozier. |
| `marian_apparitions_icon` | A gold Marian monogram (interlaced M and A) under a small crown, surrounded by twelve gold stars. |
| `mass_calendar_icon` | A gold calendar page with two rings on top and four square blocks. |
| `popes_icon` | The papal tiara above the crossed keys of Saint Peter, in gold. |
| `priesthood_icon` | A gold chalice with a stole draped across it, inside a twisted gold rope border. |
| `religious_order_icon` | A painted group of founders of religious orders in habits (Franciscan, Dominican, Benedictine), with their emblems behind them. |
| `sacred_symbols_icon` | A gold cross at the centre with a dove, a chalice, an open book with Alpha and Omega, grapes and wheat around it. |
| `saints_icon` | A gold eight-pointed star of light with long rays. |

### Prayer categories (9)
| File | Subject |
|---|---|
| `prayer_category_eucharistic` | Gold sheaves of wheat and a bunch of grapes with vine leaves. |
| `prayer_category_everyday` | Two gold hands joined in prayer. |
| `prayer_category_favorites` | A gold Sacred Heart with a crown of thorns, flames and a small cross on top. |
| `prayer_category_holy_spirit` | A gold dove descending with wings spread, rays of light behind it. |
| `prayer_category_marian` | A gold rosary hanging straight down, with its crucifix. |
| `prayer_category_occasional` | A gold anchor (the anchor of hope) with a small cross at the top. |
| `prayer_category_penitential` | A gold Latin cross with a crown of thorns hanging on it. |
| `prayer_category_saints` | A single lit gold candle in a candlestick, with a soft glow around the flame. |
| `prayer_category_sequences` | A gold circle of rosary beads around a small cross in the centre. |

**Painted icons** (`biblical_characters_icon`, `holy_mass_icon`,
`religious_order_icon`, `liturgical_vestments_icon`, `catechism_icon`): recolour
only the enamel disc and the rim's inner ring. Leave the painted figures' own
colours as they are, except for anything green that is part of the medallion.

**Not included:** `nav_bible`, `orders_icon` and `mass_text_size_icon` are not used
anywhere in the app. `mass_roman_missal` is a book picture, not a medallion.

---

## 5. Check each image before saving

- [ ] The same symbol, size and position as the green original. Lay them side by
      side, or flick between them.
- [ ] The rim is complete and round, not cut off at the edge of the frame.
- [ ] The background outside the circle is transparent, not white or checkered.
      Some generators paint a fake checkerboard: check the alpha channel.
- [ ] Numbers are spelled correctly and are two digits.
- [ ] The gold reads clearly against the enamel at small size. Shrink the image to
      28 px, the size of the number icons, and look again.
- [ ] White and gold icons: also check them on a light background.
- [ ] Save as WebP at quality 82 in
      `shared/src/commonMain/composeResources/drawable/`, named `<name>_<colour>.webp`.

Then the code needs one change: pick the icon file for the day's
`LiturgicalColor`, falling back to the green original when a colour is missing.
