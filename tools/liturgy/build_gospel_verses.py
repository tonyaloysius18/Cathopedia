#!/usr/bin/env python3
"""Build files/content/ordo/gospel_verses.json: the opening verse of every Gospel in the lectionary.

Home shows a verse from the day's Gospel. `daily_readings_2026.json` carries its own, for 2026
only; every other year takes the verse from here, so it never runs out. Texts are the same Bibles
as tools/localize_daily_readings.py (public domain; Tamil CC BY-SA, credited beside the text) and
the World English Bible for English. A missing language is left out: the app never falls back to
English Scripture.

Re-run after build_ordo.py changes the lectionary. Bibles are cached in --cache; if ebible.org answers
403 to Python, download the <code>_vpl.zip files with curl into it as <code>.zip.
"""
import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT / "tools"))
from localize_daily_readings import BOOKS, EBIBLE, POLISH, load_ebible, load_polish  # noqa: E402

ORDO = ROOT / "shared/src/commonMain/composeResources/files/content/ordo"
OPENING = re.compile(r"^(Mt|Mk|Lk|Jn) (\d+):(\d+)")


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--cache", type=Path, default=Path("/tmp/cathopedia-bibles"))
    args = parser.parse_args()
    args.cache.mkdir(parents=True, exist_ok=True)

    lectionary = json.loads((ORDO / "lectionary.json").read_text())
    openings = set()

    def walk(node):
        if isinstance(node, dict):
            if node.get("kind") == "GOSPEL":
                for option in node["options"]:
                    if m := OPENING.match(option["citation"]):
                        openings.add(m.groups())
            for value in node.values():
                walk(value)
        elif isinstance(node, list):
            for value in node:
                walk(value)

    walk(lectionary)

    # engwebu is the edition the Bible reader and the Mass readings use.
    bibles = {"en": (load_ebible("engwebu", args.cache), "World English Bible")}
    bibles |= {lang: (load_ebible(code, args.cache), name) for lang, (code, name) in EBIBLE.items()}
    bibles["pl"] = (load_polish(args.cache), POLISH[1])

    verses, missing = {}, 0
    for book, chapter, verse in sorted(openings, key=lambda o: (list(BOOKS).index(o[0]), int(o[1]), int(o[2]))):
        key = f"{BOOKS[book][0]} {chapter}:{verse}"
        # The Reina-Valera brackets words its translators supplied; brackets only distract here.
        texts = {lang: bible[key].replace("[", "").replace("]", "") for lang, (bible, _) in bibles.items() if bible.get(key)}
        missing += len(bibles) - len(texts)
        verses[f"{book} {chapter}:{verse}"] = texts
    out = {"translations": {lang: name for lang, (_, name) in bibles.items()}, "verses": verses}
    (ORDO / "gospel_verses.json").write_text(json.dumps(out, ensure_ascii=False, separators=(",", ":")) + "\n")
    print(f"{len(verses)} verses x {len(bibles)} languages; missing: {missing}")


if __name__ == "__main__":
    main()
