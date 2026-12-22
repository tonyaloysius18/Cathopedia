# App icons: image prompts

**Status:** all 31 medallions were generated with built-in imagegen and applied in the app.
The transparent 1254 × 1254 PNG masters are in `content/hub/app-icons/`. The app
bundles q70 WebPs, ten seasonal and light variants per icon, and two additional
blue variants for Rosary. See the [icon preview](app-icons-preview.jpg) and
[generation prompts](generation.json).

The app has two kinds of icon today:

- **67 gilded medallions** (gold on green enamel): bottom bar, Explore cards, prayer
  categories, settings and article numbers. These are finished, so there is nothing to generate.
- **Flat one-colour icons**: the book, map pin, rosary and morning sun on Home, and many
  more on other screens.

This file has **31 prompts** that turn the flat icons into matching medallions. Start with
the five for Home: `ic_readings`, `ic_morning_offering`, `ic_rosary`, `ic_find_mass` and `ic_clock`.

## How to generate

1. Attach [`style-reference.jpg`](style-reference.jpg), a sheet of the current icons, and say:
   "Match the gold rim, green enamel and lighting of these icons."
2. Paste one prompt from below. Make one image at a time; each prompt is complete by itself.
3. Generate **only the green version**. A script makes the violet, rose, red, white, gold
   and light-theme versions.
4. Save it under the file name in the heading, for example `ic_readings.png`.

**If the tool has a separate field for things to avoid:** text, letters, numbers, watermark,
square background, checkerboard, drop shadow, cropped rim, thin lines, flat vector, outline icon,
clutter, green on the symbol, human faces.

## Check each image

- [ ] The rim is a complete circle and is not cut off.
- [ ] Outside the circle is really transparent, not white or a painted checkerboard.
- [ ] The symbol is all gold. The script would recolour any green on it.
- [ ] It is still clear when shrunk to 24 px.
- [ ] There are no letters or numbers.

---

## Home screen

### `ic_readings`: Book (Today's Readings)

- **Used for:** Label of the Today's Readings card; stand-in where a saint, search result or saved item has no picture; Creeds, About and welcome screens
- **Replaces:** `AutoStories`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a wide open book lying flat, seen from the front, with thick curved pages, a few simple engraved lines on each page and one ribbon marker hanging from the spine. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_morning_offering`: Morning sun (Morning offering)

- **Used for:** Morning offering button
- **Replaces:** sun drawn in code (`HomePrayerShortcut`)

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a half sun rising above a straight horizon line, with seven thick, evenly spaced rays fanning out above it and one shorter gentle wave line below the horizon. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_rosary`: Rosary (Pray the Rosary)

- **Used for:** Pray the Rosary button; Resume card on the Rosary page
- **Replaces:** rosary drawn in code (`HomePrayerShortcut`), MenuBook

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a rosary with twelve large round beads forming a closed circle, a short strand of two beads hanging from the bottom, and a plain bold Latin cross at its end. Few, large beads, clearly separated, no thin chain. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_find_mass`: Map pin (Find a Mass near you)

- **Used for:** Find a Mass button; church cards in the Mass Finder; location card on church pages; pilgrimage and group pages; place line in the news
- **Replaces:** `LocationOn`, `Place`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a classic rounded map pin pointing down, and in the pin's round head a cut-out Latin cross showing the green enamel through it. A thin flat oval ring under the tip marks the spot. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_clock`: Clock (Liturgy of the Hours, Mass times)

- **Used for:** Liturgy of the Hours button on Home (French); Mass times in the Mass Finder
- **Replaces:** `Schedule`, `AccessTime`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a round clock face with a bold ring, twelve simple hour marks without numerals, two thick hands showing ten past ten, and a small cross on top of the ring. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

---

## Mass Finder

### `ic_my_location`: Use my location

- **Used for:** Use my location button
- **Replaces:** `MyLocation`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a location target: a bold ring with a solid round dot in the middle and four short thick bars pointing out at the top, bottom, left and right. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_directions`: Directions

- **Used for:** Directions buttons in the Mass Finder and on church pages
- **Replaces:** `NearMe`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a bold navigation arrowhead, a sharp four-point dart with a notch at its base, pointing to the upper right. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_open_link`: Open website

- **Used for:** Links that open an outside website
- **Replaces:** `OpenInNew`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a rounded square frame open at its upper right corner, with a thick arrow leaving through the opening towards the upper right. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

---

## Pilgrimages and groups

### `ic_group_join`: Join a group

- **Used for:** Join a group tile
- **Replaces:** `GroupAdd`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: three faceless busts standing close together, the middle one slightly taller, with a bold plus sign at the lower right. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_public_pilgrimages`: Public pilgrimages

- **Used for:** Public pilgrimages tile
- **Replaces:** `Public`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a globe with a few bold continent shapes in relief, and a pilgrim's scallop shell resting in front of its lower half. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_edit`: Edit

- **Used for:** Edit button on a pilgrimage
- **Replaces:** `Edit`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a feather quill pen held diagonally with its nib at the lower left, drawing one short curved line. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_copy`: Copy the code

- **Used for:** Copy button beside an invitation code
- **Replaces:** `ContentCopy`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: two overlapping blank sheets with rounded corners, the front one slightly lower and to the right, with a clear dark gap between them. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_paste`: Paste the code

- **Used for:** Paste button when joining a group
- **Replaces:** `ContentPaste`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a clipboard with a bold clip at the top and one blank sheet on it, with a short thick arrow pointing down onto the sheet. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

---

## Search and Mass

### `ic_history`: Recent searches

- **Used for:** Recent searches list
- **Replaces:** `History`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a round clock dial without numerals, two thick hands, its ring open on the left and ending in an arrowhead that curls anticlockwise. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_mass_parts`: Parts of the Mass

- **Used for:** Parts of the Mass list button
- **Replaces:** `List`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: three thick horizontal bars stacked evenly, each with a small bold cross in front of it on the left. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

---

## Catholic News

### `ic_news_journey`: Apostolic journeys

- **Used for:** News card without a picture: papal journeys
- **Replaces:** `FlightTakeoff`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: an aeroplane seen from the side, climbing to the upper right, with one bold curved trail behind it. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_news_mission`: Mission and world Church

- **Used for:** News card without a picture: missions
- **Replaces:** `Public`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a globe with a few bold continent shapes, topped by a Latin cross, with a plain band around its middle. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_news_document`: Church documents

- **Used for:** News card without a picture: documents
- **Replaces:** `AutoStories`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a partly unrolled parchment scroll with three engraved lines, and a round wax seal with a small cross hanging from a short ribbon at its foot. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_news`: General news

- **Used for:** News card without a picture: everything else
- **Replaces:** `Newspaper`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a folded newspaper seen from the front, with a square picture panel showing a small church and four bold blank lines for the columns. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

---

## Feedback

### `ic_bug`: Report a problem

- **Used for:** Problem option
- **Replaces:** `BugReport`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a simple rounded beetle seen from above, with six short thick legs, two small antennae and a line down its back. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_idea`: Suggest an idea

- **Used for:** Idea option; tip box on the Feedback page
- **Replaces:** `Lightbulb`, `TipsAndUpdates`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a light bulb with a simple looped filament and a ridged base, with five short thick rays around the top. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_send`: Send

- **Used for:** Send button
- **Replaces:** `Send`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a folded paper plane pointing to the upper right, with one clear fold line. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_add_photo`: Add a photo

- **Used for:** Attach a photo box
- **Replaces:** `AddPhotoAlternate`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a picture frame showing two simple hills and a round sun, with a bold plus sign at the upper right corner. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

---

## About and welcome screens

### `ic_offline`: Works offline

- **Used for:** About: works offline; welcome screen
- **Replaces:** `Storage`, `CloudOff`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a phone standing upright with a bold open book on its screen, and a small tick in a circle at the lower right. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_privacy`: Privacy

- **Used for:** About: privacy; private note on My Profile
- **Replaces:** `Lock`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a closed padlock with a thick rounded shackle and a small cross-shaped keyhole. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_code`: Source code

- **Used for:** About: GitHub link
- **Replaces:** `Code`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: two bold angle brackets facing outwards, one on the left and one on the right, with a thick slanted bar between them. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_email`: Contact

- **Used for:** About: contact by email
- **Replaces:** `Email`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a closed envelope with a bold V-shaped flap, sealed by a round wax seal with a small cross. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

---

## Prayer read-aloud player

### `ic_play`: Play

- **Used for:** Play button
- **Replaces:** `PlayArrow`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: one large solid triangle with softly rounded corners, pointing right and optically centred. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_pause`: Pause

- **Used for:** Pause button
- **Replaces:** `Pause`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: two thick upright bars with softly rounded ends, side by side. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_previous`: Previous part

- **Used for:** Previous button
- **Replaces:** `SkipPrevious`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a solid triangle pointing left with a thick upright bar touching its tip on the left. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

### `ic_next`: Next part

- **Used for:** Next button
- **Replaces:** `SkipNext`

```text
A premium Catholic app icon: a perfectly round medallion seen straight on, filling the square frame with a small even margin. A thick, polished, high-relief gold rim with a bright highlight on the upper left and a soft inner bevel. Inside, a smooth glossy enamel disc in deep emerald green, #002013 at the edges to #0B3A2A near the centre. In the centre, sculpted in raised polished gold with crisp edges and warm reflections: a solid triangle pointing right with a thick upright bar touching its tip on the right. The symbol fills about 60% of the disc, centred, with clear green enamel all around it. Large, simple, bold shapes that stay readable at 24 pixels. Everything on the disc is gold; nothing except the enamel is green. Elegant and reverent, light from the upper left, matching a set of gilded medallion icons. No text, letters or numbers. Transparent background outside the circle, no drop shadow, no square backdrop. Square, 1254 x 1254 px, PNG with alpha.
```

---

## Flat icons that need no new image

A medallion for these already exists, so the code can use it.

| Flat icon in the code | Use this medallion |
|---|---|
| `Search` | `nav_search` |
| `Bookmark`, `BookmarkBorder` | `ic_saved` |
| `Share` | `ic_share` |
| `Link` | `ic_related` |
| `Message` | `ic_feedback` |
| `Language` | `ic_language` |
| `Info` | `info` |
| `Person` | `ic_profile` |
| `Event`, `CalendarMonth` | `mass_calendar_icon` |
| `Church` | `nav_home` |
| `TravelExplore` | `nav_explore` |
| `ArrowBack` | `back_arrow` |

`mass_calendar_icon` is only 192 px. That is enough at small sizes, but not for large ones.

## Flat icons to keep flat

These are small signs, not pictures. A medallion this small would be unreadable and would
crowd the screen.

| Icon | Why |
|---|---|
| `KeyboardArrowRight`, `KeyboardArrowLeft`, `KeyboardArrowDown`, `ChevronRight`, `ArrowForward`, `ArrowForwardIos`, `ArrowDropDown` | Arrows at the end of rows and buttons, 14 to 20 dp |
| `Close`, `Check`, `Add`, `MoreVert` | Clear, tick, add and menu marks inside fields, chips and rows |
| `Delete` | The bin on the red, animated Delete button on My Profile; gold would weaken the warning |

The small text ornaments ✦, ♔ and ♛ on entry lists also stay as text.

## The 67 finished medallions

Listed for completeness. Their prompts are in
[`theme-icons/theme-icon-prompts.md`](../theme-icons/theme-icon-prompts.md),
[`explore/explore-icons-image-prompts.md`](../explore/explore-icons-image-prompts.md) and the
other briefs in this folder.

`01`, `02`, `03`, `04`, `05`, `06`, `07`, `08`, `09`, `10`, `11`, `12`, `13`, `14`, `15`, `nav_home`, `nav_explore`, `nav_prayers`, `nav_search`, `nav_settings`, `back_arrow`, `info`, `connected_person`, `ic_about`, `ic_appearance`, `ic_check`, `ic_feedback`, `ic_language`, `ic_notification`, `ic_saved`, `ic_profile`, `ic_filter`, `ic_share`, `ic_related`, `ic_source`, `ic_text_smaller`, `ic_text_larger`, `ic_keep_screen_on`, `bible_icon`, `apostles_icon`, `biblical_characters_icon`, `catechism_icon`, `churches_shrines_icon`, `eucharistic_miracles_icon`, `holy_mass_icon`, `holy_see_icon`, `liturgical_feasts_icon`, `feast_calendar_icon`, `liturgical_vestments_icon`, `marian_apparitions_icon`, `mass_calendar_icon`, `popes_icon`, `priesthood_icon`, `religious_order_icon`, `sacred_symbols_icon`, `saints_icon`, `quizzes_icon`, `pilgrimage_icon`, `prayer_category_eucharistic`, `prayer_category_everyday`, `prayer_category_favorites`, `prayer_category_holy_spirit`, `prayer_category_marian`, `prayer_category_occasional`, `prayer_category_penitential`, `prayer_category_saints`, `prayer_category_sequences`

## Putting them in the app

1. Save each image as WebP, quality 70, in `shared/src/commonMain/composeResources/drawable/`.
2. Add its name to `ICONS` in `tools/recolor_theme_icons.py` and run the script with
   `--only <name>` to make the seasonal and light versions.
3. Draw it with `themedPainter(Res.drawable.<name>)` instead of `Icon(...)`, **without a tint**.
   A tint would paint the whole medallion one flat colour.
4. Draw it at 24 dp or more. The book beside "Today's Readings" is 15 dp now and needs to grow.
5. The Rosary page is always blue, so `ic_rosary` also needs `--colors blue` there.
