# Reading icons (smaller text, larger text, keep screen on): image prompts

**Status: completed 16 December 2026.** Three green originals and 30 theme variants are
bundled and applied to `PrayerDetailScreen`. PNG masters are in `content/icons/actions/`.
[64px preview and validation](reading-icons/) · [Generation prompts](reading-icons-generation.json).
Text controls dim to 40% at their limits; the sun is dim when off and full when on.

Three small medallions for the top of the prayer page (`PrayerDetailScreen`). Today they are
plain gold rings with the text "A−", "A+" and "☀"; these images replace them so they match the
back arrow and favourite heart beside them. Same gilded style as the action icons
(`action-icons-prompts.md`).

| New file | Where it appears | What it does |
|---|---|---|
| `ic_text_smaller` | Left of the prayer title | Makes the prayer text smaller |
| `ic_text_larger` | Right of the prayer title | Makes the prayer text larger |
| `ic_keep_screen_on` | Top bar, beside the favourite heart | Stops the phone dimming and locking while you pray (on when gold) |

`mass_text_size_icon` (a single green "Aa" medallion) already exists, but there is no smaller or
larger version, so it can't tell the two buttons apart. Use it as the **style reference** for
the two text icons: same gold "Aa" letterforms.

**Make only the green originals.** Once they are in
`shared/src/commonMain/composeResources/drawable/`, add the three names to `ICONS` in
`tools/recolor_theme_icons.py` and run it: it makes the 5 dark-theme and 5 light-theme colours
and regenerates `ThemedIcons.kt`.

---

## Size and legibility

Shown at about 40 dp. The symbol must be bold and simple, filling about 60% of the disc; the
gold rim about 7% of the diameter. Check each at 64 × 64 px: the minus and plus must be obvious.

---

## Master prompt

Use once per icon, with that icon's **Subject** below:

> A premium Catholic app icon: a perfectly round medallion seen straight on, filling the
> square frame with a small margin. A polished, high-relief **gold** rim with a bright specular
> highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in
> **deep emerald green, `#062E14` at the edges to `#0E4A22` at the centre**, like vitreous
> enamel. In the centre, the subject is sculpted in raised, polished gold with crisp, bold
> edges and warm reflections. Large, simple and instantly readable even when shown very small.
> Elegant, reverent, consistent lighting from the upper left. Transparent background outside
> the circle, no drop shadow on the background. 1254 × 1254 px, PNG with alpha.
>
> **Subject:** {SUBJECT}

**Negative prompt / avoid:** flat vector, cartoon, outline-only icon, thin strokes, tiny
details, matte plastic, gradient background, square tile, drop shadow outside the circle,
words, watermark, off-centre subject, cropped rim.

---

## Subjects

### `ic_text_smaller`
> A bold serif gold letter "A" slightly left of centre, of medium size, with a thick short
> gold **minus sign** to its upper right. Only these two shapes, nothing else.

### `ic_text_larger`
> A bold serif gold letter "A" slightly left of centre, noticeably **larger** than in a normal
> icon, with a thick gold **plus sign** to its upper right. Only these two shapes, nothing else.

### `ic_keep_screen_on`
> A radiant gold sun: a solid round disc in the centre with twelve short, thick, evenly spaced
> rays, the rays alternating long and short. Bold and simple.

---

## Checklist when the files arrive

1. Save as `ic_text_smaller.webp`, `ic_text_larger.webp`, `ic_keep_screen_on.webp`
   (WebP, quality 82, 512 px) in `composeResources/drawable/`; keep the PNG masters in
   `content/icons/actions/`.
2. Add the three names to `ICONS` in `tools/recolor_theme_icons.py`, then run
   `python3 tools/recolor_theme_icons.py` and
   `python3 tools/recolor_theme_icons.py --colors light_green light_violet light_rose light_red light_gold --size 384`.
3. In `PrayerDetailScreen.kt`, change `TextSizeButton` to draw
   `Image(themedPainter(Res.drawable.ic_…))` instead of the text label (dim to 40% when the
   limit is reached; keep-screen-on dim when off, full when on, like the heart), and add the
   named imports.
