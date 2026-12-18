# Explore card icons: image generation brief

**Status:** generated and applied on 18 December 2026 using built-in imagegen.
The ten transparent 1254×1254 PNG masters are in `content/hub/explore/icons/`;
q70 WebPs replace the former icons in Compose resources. All five seasonal
colours and five light variants have been regenerated, and Feast Calendar uses
its own icon with seasonal theme support. Quizzes now uses its own four-card
medallion, with all ten seasonal variants.

See the [first nine icons](explore-icons/explore-icons-preview.jpg),
[Quizzes icon preview](explore-icons/quizzes-icon-preview.jpg),
[seasonal contact sheet](explore-icons/explore-icons-seasons.jpg),
[generation prompts and provenance](explore-icons-generation.json), and
[export validation](explore-icons/validation.json). Android and iOS compilation
passed; see the [build check](explore-icons/build-check.json).

Ten round medallion icons for the Explore cards. They replace the flat gold line
emblems on the cards below, so that every card matches the rich, painted medallions
already used for Holy See, Catechism, Sacred Symbols, The Catholic Church, Biblical
Characters, Religious Orders and Liturgical Vestments. See
`explore-icons-before.jpg`: the top row is the style to match, the bottom row is
what is being replaced.

| # | File | Card | Previous icon |
|---|------|------|-------|
| 1 | `priesthood_icon` | The Priesthood | flat chalice and stole |
| 2 | `feast_calendar_icon` | Feast Calendar | borrowed the Liturgical Feasts icon |
| 3 | `liturgical_feasts_icon` | Liturgical Feasts | flat chalice with rays |
| 4 | `popes_icon` | Popes | flat tiara and keys |
| 5 | `saints_icon` | Saints | flat compass star |
| 6 | `apostles_icon` | Apostles | flat cross |
| 7 | `marian_apparitions_icon` | Marian Apparitions | flat Marian monogram |
| 8 | `eucharistic_miracles_icon` | Eucharistic Miracles | flat monstrance |
| 9 | `churches_shrines_icon` | Churches & Shrines | flat church outline |
| 10 | `quizzes_icon` | Quizzes | plain gold check mark (`ic_check`) |

## The style to match

- **Shape:** one perfect circle, front-on, filling the square image edge to edge.
- **Rim:** a thick, glossy, polished gold rim, with beaded highlights and a soft
  warm glow around the outside, like the Holy See and Catechism icons.
- **Field:** deep **emerald-green enamel**, smooth and slightly glossy, inside the rim.
- **Scene:** a small, richly painted scene in full colour sits on the green field,
  in the style of a gilded devotional painting: warm golden light, fine detail,
  rich reds, blues, whites and creams, and polished gold objects. Figures look
  reverent and dignified. The scene stays inside the rim and is not cropped by it.

## Rules for all ten

- **Size:** 1254×1254 px, square, PNG.
- **Transparent background is required.** Only the medallion has pixels: no room,
  sky, shadow or square behind it. The icon sits on dark purple in dark mode and
  on cream in light mode.
- **Keep the green to the enamel field.** The app recolours the green enamel to
  violet, red, rose, white or gold for each liturgical season, and any other green
  turns with it. So draw leaves, palms and garlands in **gold**, not green, and
  dress no figure in green.
- **No lettering at all.** The app ships in 9 languages: no words, initials,
  numbers or dates, and no "IHS" or "AM" monograms.
- **Read at small size.** The icon is drawn at 35–48 dp. Keep one clear subject
  in the centre with large, simple shapes. Detail is welcome, clutter is not.
- No watermark, signature or square frame.

**Negative prompt (all ten):** `text, letters, words, numbers, monogram, initials,
watermark, signature, square frame, background scenery outside the circle, drop
shadow, cropped edges, flat vector, line art, outline icon, cartoon, low detail,
blurry, green clothing, green leaves, distorted faces, extra fingers`

**Shared opening (start every prompt with this):**

> A round gilded medallion icon, perfectly circular and front-on, on a transparent
> background. A thick, glossy, polished gold rim with beaded highlights and a soft
> warm glow. Inside, a smooth deep emerald-green enamel field. On the field, a
> richly painted devotional scene in full colour with warm golden light and fine
> detail:

---

## 1 · `priesthood_icon`: The Priesthood

> …a bishop in a white-and-gold mitre and cope lays both hands on the bowed head
> of a young man kneeling in a white alb, at his ordination. Behind them, on a
> small gold altar, a gleaming gold chalice with a white host above it, and a
> red-and-gold stole draped across the altar's edge. A soft beam of golden light
> falls from above onto the kneeling man.

## 2 · `feast_calendar_icon`: Feast Calendar (new)

> …an ornate gold **liturgical-year wheel**, like a jewelled astrolabe, divided
> into enamel segments of **violet, white, red, rose and gold** (no green
> segment), with a small radiant white host at its centre and no numbers. A
> bright gold **star** shines above the wheel. In front of it, a lit white
> candle in a gold candlestick, and a few **white lilies** with gold leaves.

*Why no green segment:* the season recolouring would turn it with the field.

## 3 · `liturgical_feasts_icon`: Liturgical Feasts

> …a tall, lit white **Paschal candle** with a red cross and five gold studs,
> rising from a cluster of **white Easter lilies** with gold leaves. Beside it,
> a gold **star of Bethlehem** with a long glowing tail, and a small **white dove**
> descending in golden light. Festive gold sparkles float around.

*It stands for all the great feasts:* Easter (candle and lilies), Christmas
(star), Pentecost (dove).

## 4 · `popes_icon`: Popes

> …the gold-and-silver **crossed keys of Saint Peter** tied with a red cord, under
> a jewelled gold **papal tiara** with three crowns. Behind them rises the great
> **dome of Saint Peter's Basilica** in warm cream stone, with golden light
> streaming from behind the dome. A papal ferula, a slender gold staff topped by
> a cross, stands at one side.

*No real pope:* no face or figure of a recognisable pope.

## 5 · `saints_icon`: Saints

> …three haloed saints standing together in golden light, shown from the waist
> up: in the centre a **bishop** in a white-and-gold mitre holding a crozier;
> on the left a **nun** in a black-and-white habit holding a lily; on the right
> a **martyr** in a red cloak holding a gold palm. Their halos are glowing gold
> discs. Behind them, soft rays and a few drifting gold stars.

*No particular saints:* the figures are generic and carry no names.

## 6 · `apostles_icon`: Apostles

> …**Pentecost**: a small group of the Apostles, seen from the waist up, gathered
> close and looking upward, in red, blue and cream robes, each with a small
> **tongue of flame** above his head and a gold halo. Above them a **white dove**
> with outstretched wings descends in a burst of golden rays. In front, Saint
> Peter holds two gold keys.

## 7 · `marian_apparitions_icon`: Marian Apparitions

> …**Our Lady** appearing on a soft white cloud, in a white gown and a sky-blue
> mantle, hands joined in prayer, a crown of **twelve gold stars** around her
> head, surrounded by an oval of golden light. Small **white and golden roses**
> rest on the cloud at her feet. Below, a small child visionary kneels in
> wonder, seen from behind.

*Generic:* not one particular apparition, so the icon covers all of them.

## 8 · `eucharistic_miracles_icon`: Eucharistic Miracles

> …a radiant gold **monstrance** with a large sunburst of rays. At its centre, a
> glowing white **host** with a faint crimson blush in its middle, the sign of a
> Eucharistic miracle, shown reverently and not graphically. Two small kneeling
> **angels** in white and gold adore it from either side, and a gold chalice
> stands at its foot.

*Reverent:* no blood drops, wounds or flesh.

## 9 · `churches_shrines_icon`: Churches & Shrines

> …a grand **basilica** in warm cream stone with a large gold-ribbed dome, a
> rose window and a tall bell tower with a gold cross, its windows glowing
> warm gold. In front, a wide flight of steps with two or three tiny
> **pilgrims** climbing, one holding a lit candle. Golden evening light, with a
> few gold stars above the dome.

*Generic:* not one particular church.

---

## 10 · `quizzes_icon`: Quizzes (new, added after the first nine)

Uses the same shared opening, rules and negative prompt as the nine above.

> …a small fan of **four gilded holy cards**, spread as if just dealt, each with
> a cream face and a fine gold border, showing one emblem apiece: a **gold
> halo**, a **gold chalice with a white host**, a **scallop shell** and an
> **open book**. In front of the fan rests a **gold laurel wreath** tied with a
> **red silk ribbon**, like a prize. Behind the cards rises a soft burst of
> golden rays, with a few gold sparkles.

*Why these emblems:* they stand for the four quiz topics: Saints (halo),
Sacraments (chalice), Symbols (shell) and the Bible (open book), and match
the Quizzes card art. The wreath is gold, not green, so the season
recolouring leaves it alone. The cards carry no question marks or ticks:
those are lettering in all but name.

To apply: save as `quizzes_icon.webp`, add `"quizzes_icon"` to `ICONS` in
`tools/recolor_theme_icons.py` and rerun it, then in `ExploreScreen.kt` swap
`icon = Res.drawable.ic_check` on the Quizzes card for
`Res.drawable.quizzes_icon` (with its own named import line).

## Delivering

1. Keep the PNG masters under `content/hub/explore/icons/`.
2. Save WebP copies at **q70** with the alpha channel kept, as
   `shared/src/commonMain/composeResources/drawable/<file>.webp`, overwriting
   the old icon with the same name. `feast_calendar_icon.webp` is new.
3. Run `python3 tools/recolor_theme_icons.py` to remake each icon's season
   colours (`_violet`, `_rose`, `_red`, `_white`, `_gold` and the `_light_*` set).
   `feast_calendar_icon` must first be added to `ICONS` in that script.
4. In `ExploreScreen.kt`, point the Feast Calendar card at
   `Res.drawable.feast_calendar_icon` (it needs its own named import line), then
   rebuild.
