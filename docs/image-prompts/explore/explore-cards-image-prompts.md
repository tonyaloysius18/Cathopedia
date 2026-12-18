# Explore: Feast Calendar and Quizzes card art

**Status:** generated and applied on 18 December 2026. PNG masters are in
`content/hub/explore/`; transparent q70 WebPs are bundled in Compose resources.
`FeastCalendarCard` and the `feast_calendar_quizzes` row in `ExploreScreen.kt`
now use their dedicated artwork.

Generation prompts and source provenance: [generation record](explore-cards-generation.json).
Review both card surfaces in the [preview](explore-cards/explore-cards-preview.jpg).
Dimensions, alpha preservation and clear title regions were checked in the
[validation report](explore-cards/validation.json).

The two cards sit **side by side** at the top of Explore, in the same half-width
layout as **Sacred Symbols** and **The Catholic Church** below them. Their art
must look like it belongs to that set: compare with `explore_sacred_symbols` and
`explore_holymass`.

House style: rich, glossy **gilded-emblem** illustration, with polished gold,
deep burgundy-red and forest-green velvet, warm cream, white lilies and soft
golden light. Reverent, jewel-like, finely detailed.

## Rules for both images

- **Transparent background is required.** Deliver a PNG with a real alpha
  channel and nothing behind the subject. The card is dark purple in dark mode
  and pale in light mode, so the art must look right on both.
- **Size: 1536×1024 (3:2).** The card is a little wider than tall and shows the
  art aligned to the right.
- **Composition:** the subject fills the **upper and right part** of the frame.
  Keep the **bottom-left quarter** empty, because the card prints its title and
  a two-line subtitle there, and the **top-left corner** clear for the small
  round medallion. Nothing cropped at the edges.
- **No lettering, numbers or dates.** The app ships in 9 languages, so calendar
  pages show only decorative marks and quiz cards show only symbols.
- No watermark, signature or border.

**Negative prompt (both):** `text, letters, words, numbers, digits, dates,
question mark, lettering, labels, watermark, signature, frame, border,
background scenery, room, sky, floor, cartoon, flat vector, low detail, blurry,
distorted hands, extra fingers`

---

## 1 · `explore_feast_calendar.png`: Feast Calendar

> Rich gilded-emblem illustration, warm golden light, transparent background.
> On the right, an **ornate golden liturgical calendar wheel**, like a
> jewelled astrolabe ring, divided into segments enamelled in the **liturgical
> colours**: violet, white, green, red and rose, with no numbers or writing.
> At its centre glows a small **gold monstrance-like sunburst** with a white
> host. In front of the wheel lies an **open illuminated book** with cream
> parchment pages, red and gold ribbon markers trailing over the edge. Beside it
> stand a **lit Advent-style white candle** in a gold candlestick and a sprig of
> **white lilies** with a few **wheat ears**. A small **gold star** shines above
> the wheel. Faint gold sparkles float around. The bottom-left quarter of the
> image is empty transparency. Elegant, reverent, highly detailed, glossy
> polished gold. 3:2.

*Optional variant:* replace the wheel with **five small gold-framed enamel
medallions** arranged in a gentle arc, one in each liturgical colour, each
holding a tiny feast emblem (a star for Christmas, a lily for Easter, a dove
for Pentecost, a crown for Christ the King, a heart for the Sacred Heart).

---

## 2 · `explore_quizzes.png`: Quizzes

> Rich gilded-emblem illustration, warm golden light, transparent background.
> On the right, a small **fan of four ornate gilded cards**, like holy cards,
> spread as if just dealt. Each card has a cream face with a gold border and
> shows one emblem: a **saint's halo with a small cross**, a **gold chalice with
> a host**, a **scallop shell**, and an **open Bible**. In front of the fan
> rests a **gold laurel wreath** tied with a red silk ribbon, as a gentle prize.
> A soft **golden radiance of fine rays** rises behind the cards, with a **lit
> white candle** in a gold candlestick on one side and a sprig of **olive
> leaves** on the other. Faint gold sparkles float around. The bottom-left
> quarter of the image is empty transparency. Joyful but reverent, highly
> detailed, glossy polished gold. 3:2.

*Optional variant:* swap the laurel wreath for a **gold medal with a small
cross** on a red ribbon.

---

## Delivering

1. Keep the PNG masters under `content/hub/explore/`.
2. Save WebP copies at **q70** with the alpha channel kept, as
   `shared/src/commonMain/composeResources/drawable/explore_feast_calendar.webp`
   and `explore_quizzes.webp`.
3. In `ExploreScreen.kt`, point the two cards at `Res.drawable.explore_feast_calendar`
   and `Res.drawable.explore_quizzes` (each needs its own named import line),
   then rebuild.

**Reframed for the app (2026-12-18):** the generated subjects were small inside a
1536×1024 canvas, so they looked tiny next to the other cards. The bundled WebPs are
cropped to the subject and placed on a portrait canvas (1034×1300 and 1207×1300), the
same way `explore_holymass` is framed, so they fill the card's height. The PNG masters
in `content/hub/explore/` are untouched. The cards now sit as a pair after Religious
Orders in Topic Hubs.
