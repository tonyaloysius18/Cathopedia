# Catholic News feed

The Home screen's **Catholic News** carousel and the **Catholic News**
screen ("See all") read one hand-curated file:

`shared/src/commonMain/composeResources/files/news/news.json`

The same file does two jobs:

1. **It ships inside the app** as the offline fallback.
2. **It is the live feed.** On each launch the app fetches it from
   `raw.githubusercontent.com/tonyaloysius18/Cathopedia/main/...`, so a
   change **merged to `main`** reaches every install within minutes, with
   no app release. Edits on `stage` stay invisible until merged.

The app keeps the newest of the bundled, cached and remote copies, compared
by `updated`. **Bump `updated` on every edit**, or installed apps keep their
cached copy.

## Item fields

| Field | Notes |
| --- | --- |
| `id` | Stable, lowercase, unique (also the image filename). |
| `kind` | `"news"` or `"event"`. Events get a countdown ("In 287 days", "Tomorrow", "Happening now"). |
| `theme` | The card's colours and glyph: `"wyd"` (official WYD Seoul palette), `"papal"` (crossed keys), `"journey"` (plane), `"cardinal"` (galero), `"mission"` (globe), `"document"` (book) or `"default"`. |
| `pinned` | Pinned items come first, soonest `start` first; the rest are sorted newest `published` first. |
| `published` | `YYYY-MM-DD`. |
| `start`, `end` | Event dates (`end` optional). |
| `expires` | Last day a **news** item is current; the day after, it moves to **Past**. Events move to Past the day after their `end` (or `start`). **Always set it, on events too**: app builds from before the Past filter (Nov 2026) drop an item entirely after `expires`. A news item without it stays current for 30 days after `published`. |
| `image` | **Required**: `"images/<id>.webp"` (960×540; a transparent left side lets the card colour show behind the title). Freely licensed Commons photos are fine. Only an item with an official `badge` may leave it `null`. `tools/validate_news.py` fails without it. |
| `imageAuthor`, `imageLicense`, `imageSource` | Credit for `image`, shown on the detail page as "Photo: author · licence · Wikimedia Commons" and linking to `imageSource`. Required for any CC photo. |
| `badge`, `badgeCredit` | An official logo (transparent WebP) shown on the card. Use a light theme (like `"wyd"`) for logos made for white (e.g. `"images/wyd-seoul-2027-logo.webp"`) and its credit line on the detail page. Only with the owner's consent; delete both fields on `main` to withdraw it from every install. |
| `tagline` | Optional per-language line shown large on the detail banner, as `"quote — reference"` (e.g. the event's theme verse). |
| `source` | Display name of the official source ("Vatican News"). |
| `url` | Per-language map of official links; `en` is the fallback. |
| `title`, `location`, `summary`, `body` | Per-language maps (en, fr, es, it, pt, de, nl, pl, ta). Missing languages fall back to English. Separate `body` paragraphs with a blank line (`\n\n`). |

## Current, upcoming and past

Each item's status comes from its own dates (`NewsItem.status`):

| Status | Rule |
| --- | --- |
| Upcoming | an event whose `start` is after today |
| Happening now | an event between `start` and `end` |
| Current | a news item on or before `expires` |
| Past | anything after that |

Home shows the first 5 items that are **not past**. The News screen has a
filter: **Latest** (default: everything not past, as on Home), **Upcoming**
(soonest first), **Happening now** and **Past** (most recent first). Past
items stay under Past for a year after they end, then leave the app, so
there's no need to delete them by hand; a past event shows an "Ended" pill.

## Editorial rules

- Only facts confirmed by an official source (Vatican News, Holy See Press
  Office, the event's own site), and always link to it.
- Write the summary and body in our own words. Never paste an article.
- Every item needs an image. Prefer a photo of the event or person; otherwise the
  place (basilica, square, city); otherwise a portrait, statue or painting of the
  subject. Never show a different person or event as if it were the subject. With
  no free image, leave the item out.
- Images: our own art, or Wikimedia Commons photos under CC BY / CC BY-SA / CC0 /
  public domain, always credited. No press-agency or Vatican Media photos.
  The WYD Seoul logo needs the Foundation's written consent: see
  `docs/permissions/wyd-seoul-logo-request.md`.
- Health and other sensitive stories: plain facts, no speculation, and an
  invitation to prayer at most.

Check: `python3 tools/validate_news.py` (also run by the pre-push hook and the
"Catholic News feed validation" GitHub workflow).

Card UI: `ui/screens/news/NewsCards.kt`. Screens: `NewsScreen.kt`.
Loader: `data/CatholicNews.kt`. UI strings: `screen.news.*` in
`content/strings/screens.<lang>.json`.
