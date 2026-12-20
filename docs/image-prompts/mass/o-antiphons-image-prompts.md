# The O Antiphons: image generation brief

Article `art.mass.o_antiphons`, Holy Mass hub, The Liturgical Year section,
3rd article (after The Advent Wreath). Added 2026-12-21. It uses the picture-card
layout: one image and one card for each antiphon.

| # | Asset | Antiphon | Shows |
| --- | --- | --- | --- |
| 1 | `antiphon_sapientia.png` | O Sapientia, 17 Dec | Closed leather-bound Bible with a gold cross, soft rays of light behind it |
| 2 | `antiphon_adonai.png` | O Adonai, 18 Dec | The burning bush: a green bush wrapped in flame, not burnt up |
| 3 | `antiphon_radix.png` | O Radix Jesse, 19 Dec | A cut tree stump with one green shoot growing from it |
| 4 | `antiphon_clavis.png` | O Clavis David, 20 Dec | A large ornate golden key |
| 5 | `antiphon_oriens.png` | O Oriens, 21 Dec | The sun rising over hills, with rays |
| 6 | `antiphon_rex.png` | O Rex Gentium, 22 Dec | A royal golden crown with jewels |
| 7 | `antiphon_emmanuel.png` | O Emmanuel, 23 Dec | The Christ Child asleep in a wooden manger of straw, with a soft halo |

## Delivering

Keep the PNG master in `content/hub/mass/`. Export `<asset>.webp` at quality 70,
**keeping the alpha channel**, into `shared/src/commonMain/composeResources/drawable/`.

## House style (all seven)

Match `symbol_crown`, `symbol_advent_wreath` and `candle_votive`: a warm, realistic,
classical painted illustration, rich gold and deep colour, soft light from the upper left.

- **Transparent background**: a PNG with a real alpha channel. No scene box, no floor, no shadow box.
- **Square 1:1, 1024×1024**, subject centred, filling about 85% of the frame.
- **No text, no letters, no numbers, no watermark.**
- Oriens is a landscape by nature: keep it a compact vignette (sun, rays and a few hills)
  with soft edges that fade to transparent, not a rectangle.
- The crown (6) must look different from `symbol_crown` (no red velvet cap): an open golden crown.

**Negative prompt (all):** `text, letters, words, labels, watermark, signature, frame,
rectangle background, cartoon, anime, flat vector, low detail`

## Prompts

1. **Sapientia**: A closed, antique leather-bound Bible with a gold cross on the cover and a red ribbon
   bookmark, standing slightly angled, with soft golden rays of light radiating behind it. Transparent background.
2. **Adonai**: The burning bush from Exodus: a green leafy desert bush wrapped in bright flames,
   yet the leaves stay green and unburnt, on a small patch of rocky ground. Transparent background.
3. **Radix Jesse**: An old cut tree stump with visible rings and roots, and one fresh green shoot with
   a few leaves growing from the top. Small tuft of grass at the base. Transparent background.
4. **Clavis David**: A large, ornate antique golden key with a trefoil bow and an elaborate bit,
   shown diagonally. Transparent background.
5. **Oriens**: A golden sun rising over gentle blue-green hills, with long soft rays fanning upward.
   A compact vignette whose edges fade softly into transparency. Transparent background.
6. **Rex Gentium**: An open royal golden crown with fleur-de-lis points, set with rubies and sapphires,
   no velvet cap. Transparent background.
7. **Emmanuel**: The Christ Child sleeping peacefully, swaddled in white cloth, lying on straw in a simple
   wooden manger, with a soft golden halo behind his head. Reverent, gentle. Transparent background.
