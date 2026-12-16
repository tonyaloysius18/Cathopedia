# Action icons (filter, share, related, source): image prompts

**Status: completed 16 December 2026.** The four green originals and 40 theme variants are bundled,
`ThemedIcons.kt` is regenerated, and the action buttons use `themedPainter`.
PNG masters: `content/icons/actions/`. Preview and validation: [`action-icons/`](action-icons/).
The Related heading and action use the chain medallion; existing type-specific connection chips
keep their medallions. External full-text links use the Source medallion.

This brief supplies four action medallions matching the existing gilded icon set
(see `theme-icon-prompts.md`).

| New file | Replaces | Where it appears |
|---|---|---|
| `ic_filter` | `Icons.Default.FilterList` | Filter and sort button: Saints, Popes, Apostles, Churches, Apparitions, Miracles, Feasts lists (`EntityListScreen`), Saints gallery (`SaintsGalleryScreen`) |
| `ic_share` | `Icons.Default.Share` | Share button on every saint / pope / church / … detail page (`EntityDetailScreen`, 2 places) |
| `ic_related` | `Icons.Default.Link` | "Related" heading and chips on detail pages (`EntityDetailScreen`, 2 places) |
| `ic_source` | `Icons.AutoMirrored.Filled.OpenInNew` | "Source" / open-in-browser links: detail pages, Home "full readings", News, College of Cardinals, Apostolic nuncios, church map card, About |

**Make only the green originals.** Once they are in
`shared/src/commonMain/composeResources/drawable/`, add the four names to `ICONS` in
`tools/recolor_theme_icons.py` and run it. It makes the 5 dark-theme colours
(violet, rose, red, white, gold) and the 5 light-theme colours (`light_*`)
automatically, and regenerates `ThemedIcons.kt`.

---

## Size and legibility

These icons are drawn **small**: 22–28 dp, inside a 40–48 dp button. So:

- The symbol must be **bold and simple**, filling about 60% of the disc, with no fine
  detail, no small text and no thin lines.
- The gold rim should be a little thinner than on the large section icons (about 7%
  of the diameter), or the symbol has no room.
- Check each result at 64 × 64 px. If the symbol is not obvious at that size,
  simplify it.

---

## Master prompt

Use this prompt once per icon, with that icon's **Subject** below:

> A premium Catholic app icon: a perfectly round medallion seen straight on, filling
> the square frame with a small margin. A polished, high-relief **gold** rim with a
> bright specular highlight on the upper left and a soft inner bevel. Inside, a
> smooth glossy enamel disc in **deep emerald green, `#062E14` at the edges to
> `#0E4A22` at the centre**, slightly darker at the edges and gently lighter near the
> centre, like vitreous enamel. In the centre, the subject is sculpted in raised,
> polished gold with crisp, bold edges and warm reflections. The symbol is large,
> simple and instantly readable even when the icon is shown very small. Elegant,
> reverent, symmetric, consistent lighting from the upper left. Transparent
> background outside the circle, no drop shadow on the background, no text.
> 1254 × 1254 px, PNG with alpha.
>
> **Subject:** {SUBJECT}

**Negative prompt / avoid:** flat vector, cartoon, outline-only icon, thin strokes,
tiny details, matte plastic, gradient background, square tile, drop shadow outside
the circle, letters or words, watermark, signature, photograph, off-centre subject,
cropped rim.

---

## Subjects

### `ic_filter` (filter and sort)
> Three horizontal gold bars stacked one above the other, each shorter than the one
> above it (long, medium, short), centred, forming a downward funnel shape like a
> sorting sieve. A small gold cross sits just above the top bar.

### `ic_share` (share)
> Three gold discs joined by two thick gold lines in a "<" shape: one disc on the
> right at the top, one on the left in the middle, one on the right at the bottom
> (the familiar share symbol). The middle disc is a little larger and carries a
> tiny engraved cross.

### `ic_related` (related entries)
> Two interlocking gold chain links, tilted at 45 degrees from lower left to upper
> right, thick and rounded, overlapping in the centre like a link symbol.

### `ic_source` (source / open the original page)
> An open gold book seen from the front, pages fanned slightly, with a bold gold
> arrow rising out of its right-hand page towards the upper right corner of the disc.
> The arrow is thick, with a solid triangular head.

---

## Checklist when the files arrive

1. Save as `ic_filter.webp`, `ic_share.webp`, `ic_related.webp`, `ic_source.webp`
   (WebP, quality 82, 512 px is enough) in `composeResources/drawable/`.
2. Add the four names to `ICONS` in `tools/recolor_theme_icons.py`, then run
   `python3 tools/recolor_theme_icons.py` (all colours) and
   `python3 tools/recolor_theme_icons.py --colors light_green light_violet light_rose light_red light_gold --size 384`.
3. Replace the four Material icons with `Image(themedPainter(Res.drawable.ic_…))`
   at the call sites listed above. Add the named imports
   (`import com.ynotlabs.cathopedia.resources.ic_filter`, …).
