#!/usr/bin/env python3
"""Checks the Catholic News feed (composeResources/files/news/news.json).

Every item must carry a picture: either a photo/illustration in `image`, or an
official logo in `badge` (the WYD Seoul card). Photos need their credit fields,
and every file named must exist. Also checks that text fields are present in
all 9 app languages.

    python3 tools/validate_news.py            # exit 1 on any error
"""
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
NEWS_DIR = ROOT / "shared/src/commonMain/composeResources/files/news"
LANGS = ["en", "fr", "es", "it", "pt", "de", "nl", "pl", "ta"]
TEXT_FIELDS = ["title", "summary", "body", "location"]
ID_RE = re.compile(r"^[a-z0-9]+(-[a-z0-9]+)*$")


def main() -> int:
    feed = json.loads((NEWS_DIR / "news.json").read_text(encoding="utf-8"))
    errors: list[str] = []
    seen: set[str] = set()
    for item in feed.get("items", []):
        iid = item.get("id", "?")
        where = f"news item '{iid}'"
        if not ID_RE.match(iid):
            errors.append(f"{where}: id must be lowercase-with-hyphens")
        if iid in seen:
            errors.append(f"{where}: duplicate id")
        seen.add(iid)

        image, badge = item.get("image"), item.get("badge")
        if not image and not badge:
            errors.append(
                f"{where}: has no image. Add a freely licensed photo as "
                f"images/{iid}.webp (960x540) with imageAuthor/imageLicense/imageSource."
            )
        for field in ("image", "badge"):
            path = item.get(field)
            if path and not (NEWS_DIR / path).is_file():
                errors.append(f"{where}: {field} file '{path}' does not exist")
        if image:
            if image != f"images/{iid}.webp":
                errors.append(f"{where}: image should be 'images/{iid}.webp', not '{image}'")
            for credit in ("imageAuthor", "imageLicense", "imageSource"):
                if not str(item.get(credit) or "").strip():
                    errors.append(f"{where}: image needs '{credit}'")
        if badge and not str(item.get("badgeCredit") or "").strip():
            errors.append(f"{where}: badge needs 'badgeCredit'")

        for field in TEXT_FIELDS:
            value = item.get(field)
            if value is None:
                continue
            if not isinstance(value, dict):
                errors.append(f"{where}: '{field}' must be an object keyed by language")
                continue
            missing = [lang for lang in LANGS if not str(value.get(lang) or "").strip()]
            if missing:
                errors.append(f"{where}: '{field}' missing {', '.join(missing)}")

    for e in errors:
        print(f"ERROR {e}")
    print(f"news: {len(seen)} items, {len(errors)} error(s)")
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
