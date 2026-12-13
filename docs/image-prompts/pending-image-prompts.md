# Pending image prompts

## Completed: December 2026 topics (25 images, 14 December 2026)

All 25 images for the new December topics have been generated, checked for real transparency,
and bundled in the app. PNG masters are under `content/hub/` in their corresponding hub folders.
Previews and checks: [`december-2026-assets/`](december-2026-assets/).
Download ZIP: `Cathopedia Images/december-2026-topic-images.zip`.

| Brief | Images |
| --- | --- |
| [`mass/december-2026-topics-image-prompts.md`](mass/december-2026-topics-image-prompts.md) | 15: ministries (4), copes and veils (3), the six traditions (6), graveyard and cemetery (2) |
| [`holy-see/fascia-image-prompts.md`](holy-see/fascia-image-prompts.md) | 5 fascia colours |
| [`symbols/magi-gifts-image-prompts.md`](symbols/magi-gifts-image-prompts.md) | 3 gifts of the Magi |
| [`catechism/exorcism-image-prompts.md`](catechism/exorcism-image-prompts.md) | 2 forms of exorcism |

The Advent Wreath, Who Founded the Church? and Mortal and Venial Sin need no new art.

Before 13 December 2026 no image was blocking the app (checked 16 October 2026).

## Completed: Positions Given to Priests in a Diocese (17 October 2026)

All 16 `diocese_position_*` portraits are done. The PNG masters are in
`content/hub/holy_see/` and the WebP files in drawable/. See
[`holy-see/diocese-positions-image-prompts.md`](holy-see/diocese-positions-image-prompts.md).

## Completed: Sistine ceiling, panel 9 (16 October 2026)

Panel 9 now shows the **Drunkenness of Noah**, replacing the incorrect rainbow scene.
The generated source is `content/hub/holy_see/sistine_panel_09.png`; the master and bundled WebP
have been updated without changing the hotspots. Generation notes and exact pixel checks are in
`design-concepts/sistine-panel-09/`. The full brief is
`holy-see/sistine-ceiling-image-prompts.md`.

The source image, **`sistine_panel_09.png`**, is **1344×1170** (about **1.15 : 1**).
The existing hotspot is x 0.369, y 0.770, w 0.262, h 0.075 of the 1024×3103 canvas
(268×233 px at 378, 2389). Since this box includes the painted border, the scene was fitted
inside it at **(386, 2399), size 252×208**, preserving that border. The master was then
re-exported as `sistine_ceiling.webp` at quality 90. The hotspots are unchanged.

```
A small fresco panel in the style of Michelangelo's Sistine Chapel ceiling, matching soft faded fresco colours
(muted ochres, rose, sage green, pale blue) and the same painted look as the neighbouring Genesis panels.
The Drunkenness of Noah, shown modestly: on the right, the elderly white-bearded Noah lies asleep on the ground
beside a wooden wine vat, his body fully covered by a loose rose-coloured cloak. In the centre, two of his sons
walk backwards towards him with their faces turned away, holding a cloak between them to cover their father.
On the left, the third son, Ham, points towards Noah. In the background, Noah tends a grapevine with a spade.
Fully clothed figures, no nudity. Painted frame-free scene filling the whole canvas. No text, no letters,
no numerals, no watermark, no signature, no border.
```

## Briefs that are not wired into the app

These briefs exist but no screen uses them; make them only if the feature is built:

- `mass/monstrance-parts-image-prompts-v2.md`: eleven part images for monstrance part cards.
- `prayers/rosary-hero-image-prompt.md` and `prayers/rosary-interactive-image-prompt.md`: alternative Rosary art.
