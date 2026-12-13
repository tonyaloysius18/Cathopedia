# Holy Mass hub, December 2026 topics: image generation brief

**Status: all 15 images generated and bundled (14 December 2026).** PNG masters are in
`content/hub/mass/`; quality-90 WebP files with preserved alpha are in `drawable/`.
See `../december-2026-assets/` for previews and validation.

Four new Holy Mass articles, added 2026-12-13:

| Article | Id | Where |
| --- | --- | --- |
| Ministries in the Church | `art.mass.ministries` | Liturgical Roles (section 20), 2nd article |
| The Advent Wreath | `art.mass.advent_wreath` | The Liturgical Year, 2nd article: **no new art**, reuses `symbol_advent_wreath` |
| Humeral Veil, Cope and Cappa Magna | `art.mass.garments` | New section 24, "Copes and Veils" |
| The Six Liturgical Traditions | `art.mass.traditions` | Types of Mass, 2nd article |
| Graveyard or Cemetery? | `art.mass.burial` | Inside a Church, 3rd article |

| # | Asset | Shows | Status |
| --- | --- | --- | --- |
| 1 | `ministry_ordained.png` | Bishop, priest and deacon | generated |
| 2 | `ministry_instituted.png` | Lector, acolyte and catechist | generated |
| 3 | `ministry_liturgical.png` | Server, cantor, minister of Communion | generated |
| 4 | `ministry_parish.png` | Catechesis, charity, youth | generated |
| 5 | `vest_humeral_veil.png` | Priest with humeral veil and monstrance | generated |
| 6 | `vest_cope.png` | Priest in a cope | generated |
| 7 | `vest_cappa_magna.png` | Cardinal in the cappa magna | generated |
| 8 | `tradition_latin.png` | Roman Rite priest | generated |
| 9 | `tradition_byzantine.png` | Byzantine priest | generated |
| 10 | `tradition_west_syriac.png` | West Syriac (Maronite / Syriac) priest | generated |
| 11 | `tradition_east_syriac.png` | East Syriac (Syro-Malabar / Chaldean) priest | generated |
| 12 | `tradition_alexandrian.png` | Coptic priest | generated |
| 13 | `tradition_armenian.png` | Armenian priest | generated |
| 14 | `burial_graveyard.png` | Parish church with its churchyard | generated |
| 15 | `burial_cemetery.png` | A separate cemetery | generated |

## Delivering

Keep the PNG master in `content/hub/mass/`. Export `<asset>.webp` at quality 90,
**keeping the alpha channel**, into `shared/src/commonMain/composeResources/drawable/`.
No code change is needed.

## House style (all fifteen)

Match the existing figures **`mass_crossbearer.png`**, **`mass_role_acolyte.png`**
and **`cardinal_office_dean.png`**: a warm, classical painted illustration with
soft golden light from the upper left and fine detail in the fabric.

- **Transparent background is required**: a PNG with a real alpha channel. No
  room, no sky, no floor, no shadow box.
- **Square 1:1, 1024×1024.** Subject centred, filling about 85–90% of the frame.
- Calm, reverent faces. **No real, identifiable person**: never a particular
  Pope, cardinal or bishop.
- **No text, no labels, no numbers, no watermark, no signature.**
- After generating, check the alpha channel. Earlier cut-outs arrived with the
  transparency checkerboard baked into the edges.

**Negative prompt (all):** `text, letters, words, labels, watermark, signature,
background, room, church interior, sky, floor, cartoon, anime, flat vector, low
detail, modern casual clothing, recognisable real person`

---

## 1–4. Ministries in the Church (`art.mass.ministries`)

Each image is a small **group of three figures standing side by side**, full
length, feet visible, at the same scale as `mass_crossbearer.png`. The article's
point is that each tier looks different, so the vestments must be exact.

### 1. `ministry_ordained.png`

```
Three Catholic clergy standing side by side, full length, on a transparent background,
warm classical painted illustration, soft golden light from the upper left. Left: a deacon
in a white alb and a gold dalmatic, his stole worn diagonally across the left shoulder,
holding a closed Book of the Gospels. Centre: a bishop in a gold chasuble, white mitre and
pectoral cross, holding a crozier. Right: a priest in a white alb, gold chasuble and stole
hanging straight down, hands joined. Calm, reverent faces, no one recognisable. No text,
no background.
```

### 2. `ministry_instituted.png`

```
Three lay people serving in instituted ministries, standing side by side, full length, on
a transparent background, warm classical painted illustration. Left: a woman lector in
modest dark clothing holding an open red Lectionary. Centre: a man acolyte in a plain white
alb with a cincture, no stole, holding a gold ciborium covered with a veil. Right: a woman
catechist in modest clothing holding a book and a small cross, gesturing as if teaching.
No clerical collars, no stoles. No text, no background.
```

### 3. `ministry_liturgical.png`

```
Three volunteers who serve at Mass, standing side by side, full length, on a transparent
background, warm classical painted illustration. Left: a young altar server in a black
cassock and white surplice holding a lit processional candle. Centre: a cantor in smart
dark clothing holding an open hymn book, mouth slightly open in song. Right: an
extraordinary minister of Holy Communion in modest clothing holding a small gold pyx in
both hands. No stoles, no chasubles. No text, no background.
```

### 4. `ministry_parish.png`

```
Three parishioners serving their parish, standing together, full length, on a transparent
background, warm classical painted illustration. Left: a catechist with a young child,
both looking at an open children's Bible. Centre: a volunteer carrying a cardboard box of
bread and groceries for the poor. Right: a young person holding a guitar. Modest everyday
clothing, warm friendly expressions. No logos, no text, no background.
```

---

## 5–7. Humeral Veil, Cope and Cappa Magna (`art.mass.garments`)

Three single figures, **full length**, so the length and shape of each garment
can be compared. Use the **same scale** for all three. The cope and the cappa
magna must not look alike:

- the **cope** is a semicircular cloak in liturgical colour, embroidered, with a
  shield-shaped hood on the back and a metal clasp (morse) at the chest, worn
  over an alb;
- the **cappa magna** is plain red silk or wool with **no embroidery**, a large
  hood and a **very long train** trailing behind on the floor, worn over a
  cassock and lace rochet.

### 5. `vest_humeral_veil.png`

```
A Catholic priest seen from the front, full length, on a transparent background, warm
classical painted illustration. He wears a white alb, a white and gold cope, and over his
shoulders a long white silk humeral veil embroidered in gold; the ends of the veil cover
both his hands, which hold up a gold sunburst monstrance with a white Host at its centre.
His bare hands are not visible. Reverent face, eyes lowered. No text, no background.
```

### 6. `vest_cope.png`

```
A Catholic priest standing in three-quarter view, full length, on a transparent background,
warm classical painted illustration. He wears a white alb and a long semicircular gold
cope with rich embroidered orphreys down the front edges, fastened at the chest with an
ornate metal clasp (a morse). Over his shoulder you can see the shield-shaped embroidered
hood hanging on the back of the cope. He holds an open ritual book. No text, no background.
```

### 7. `vest_cappa_magna.png`

```
A Catholic cardinal in choir dress walking slowly, seen in three-quarter view from behind
and to the side, full length, on a transparent background, warm classical painted
illustration. Over a scarlet cassock and a white lace rochet he wears a cappa magna: a
plain scarlet silk cape with a large hood over the shoulders and a very long train,
several metres long, spreading out on the ground behind him. No embroidery, no ermine.
A scarlet zucchetto on his head. Face not recognisable. No text, no background.
```

---

## 8–13. The Six Liturgical Traditions (`art.mass.traditions`)

Six single priests, **waist-up, three-quarter view**, the same scale and pose in
all six, so the set reads as a family. The differences must come from the
**vestments**, which follow each tradition exactly. Faces are generic; skin
tones fit each tradition's homeland.

### 8. `tradition_latin.png`

```
A Roman Rite Catholic priest, waist-up, three-quarter view, on a transparent background,
warm classical painted illustration. He wears a white alb, a green Roman-style chasuble
with a gold orphrey cross, and a stole hanging straight under the chasuble. He holds an
elevated white Host above a gold chalice. Calm, reverent expression. No text, no
background.
```

### 9. `tradition_byzantine.png`

```
A Byzantine Catholic priest (Ukrainian Greek Catholic), waist-up, three-quarter view, on a
transparent background, warm classical painted illustration. He has a full dark beard and
wears a gold brocade phelonion (a bell-shaped cape, shorter at the front) over a sticharion,
with the epitrachelion (a single wide stole with a neck opening, embroidered with crosses)
hanging straight down in front, and epimanikia cuffs on his wrists. He holds a gold Gospel
book with an icon on its cover. No text, no background.
```

### 10. `tradition_west_syriac.png`

```
A Maronite Catholic priest, waist-up, three-quarter view, on a transparent background,
warm classical painted illustration. He wears a white kuttino (alb), a gold and red
embroidered phayno (a cope-like cape open at the front, without a hood), and the batrashil
(a single wide stole with a neck opening) hanging straight down in front. Embroidered
cuffs on his wrists. He holds a hand cross in his right hand. No text, no background.
```

### 11. `tradition_east_syriac.png`

```
A Syro-Malabar Catholic priest from Kerala, waist-up, three-quarter view, on a transparent
background, warm classical painted illustration. He wears a white kuthina (alb), a red and
gold embroidered maaphra (a cope-like cape fastened at the chest), and the urara (priest's
stole) crossing over his chest beneath it, with a zunara belt. He holds a golden chalice
covered with a veil. The St Thomas Cross is embroidered on the cape. No text, no
background.
```

### 12. `tradition_alexandrian.png`

```
A Coptic Catholic priest from Egypt, waist-up, three-quarter view, on a transparent
background, warm classical painted illustration. He has a dark beard and wears a white
tunia (long tunic) embroidered with small Coptic crosses, a white and gold batrashil (a
wide stole with a neck opening) hanging down in front, and a white hooded head covering
(the shamla) embroidered with crosses. He holds a small Coptic hand cross. No text, no
background.
```

### 13. `tradition_armenian.png`

```
An Armenian Catholic priest, waist-up, three-quarter view, on a transparent background,
warm classical painted illustration. He has a dark beard and wears a richly embroidered
gold shoorchar (a cope-like cape fastened at the chest), the porurar (priest's stole with
a neck opening) hanging down in front, and on his head the sagavard, a tall crown-shaped
headdress with a small cross on top. He holds an Armenian hand cross. No text, no
background.
```

**Check before accepting (8–13):** the Byzantine, West Syriac and Alexandrian
priests wear a **single wide stole with a neck opening**, not a Latin stole with two
ends. The Syro-Malabar urara crosses the chest. Only the Armenian wears a crown-shaped
headdress. Nobody wears a mitre.

---

## 14–15. Graveyard or Cemetery? (`art.mass.burial`)

Two small scenes cut out on transparency, at the **same scale**. They must read
differently at thumbnail size: in 14 **the church is the main subject**, with
graves around it; in 15 **there is no church building**, only a gate and graves.

### 14. `burial_graveyard.png`

```
A small stone parish church with a bell tower, seen at three-quarter angle, surrounded by
its churchyard: old weathered gravestones, a few stone crosses and green grass, all inside
a low stone wall. The graves are right beside the church walls. Warm classical painted
illustration, soft golden light. Cut out on a transparent background: no sky, no horizon.
No text, no names on the stones.
```

### 15. `burial_cemetery.png`

```
A cemetery set apart on its own land, with no church building: a wrought-iron entrance
gate with a cross on top, set in a stone wall, and behind it neat rows of gravestones and
crosses along a path lined with cypress trees, and a tall stone calvary crucifix in the
middle. Warm classical painted illustration, soft golden light. Cut out on a
transparent background: no sky, no horizon. No text, no names on the stones.
```
