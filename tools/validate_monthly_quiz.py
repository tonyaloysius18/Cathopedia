#!/usr/bin/env python3
"""Checks files/quiz/monthly.json, the monthly Bible questions the app downloads from main.

Run before pushing a new month:  python3 tools/validate_monthly_quiz.py
Remember to raise "updated" every time: installs only take a copy newer than theirs.
"""
import json, re, sys
from pathlib import Path

PATH = Path(__file__).resolve().parent.parent / "shared/src/commonMain/composeResources/files/quiz/monthly.json"
LANGS = {"en", "fr", "es", "de", "it", "nl", "pl", "pt", "ta"}


def main() -> int:
    errors = []
    data = json.loads(PATH.read_text(encoding="utf-8"))
    if data.get("schemaVersion") != 1:
        errors.append("schemaVersion must be 1")
    if not re.fullmatch(r"\d{4}-\d\d-\d\dT\d\d:\d\d:\d\dZ", data.get("updated", "")):
        errors.append('"updated" must look like 2027-01-01T00:00:00Z')
    ids = set()
    for s in data.get("sets", []):
        sid = s.get("id", "?")
        where = f"set {sid}"
        if sid in ids:
            errors.append(f"{where}: duplicate id")
        ids.add(sid)
        if not re.fullmatch(r"[a-z0-9-]+", sid):
            errors.append(f"{where}: id must be lowercase letters, digits and dashes")
        if not re.fullmatch(r"\d{4}-(0[1-9]|1[0-2])", s.get("month", "")):
            errors.append(f'{where}: "month" must be YYYY-MM')
        for field in ("title", "source"):
            bad = set(s.get(field, {})) - LANGS
            if bad:
                errors.append(f"{where}: unknown language in {field}: {sorted(bad)}")
        qs = s.get("questions", [])
        if not qs:
            errors.append(f"{where}: no questions")
        for n, q in enumerate(qs, 1):
            at = f"{where} question {n}"
            langs = set(q.get("q", {}))
            if not langs:
                errors.append(f"{at}: no text")
            if langs - LANGS:
                errors.append(f"{at}: unknown language {sorted(langs - LANGS)}")
            opts = q.get("options", {})
            if set(opts) != langs:
                errors.append(f"{at}: options must have the same languages as q ({sorted(langs)} vs {sorted(opts)})")
            sizes = {len(v) for v in opts.values()}
            if len(sizes) > 1:
                errors.append(f"{at}: every language needs the same number of options")
            for lang, v in opts.items():
                if not 2 <= len(v) <= 5:
                    errors.append(f"{at} [{lang}]: needs 2 to 5 options")
                if any(not str(o).strip() for o in v):
                    errors.append(f"{at} [{lang}]: empty option")
                if len(set(v)) != len(v):
                    errors.append(f"{at} [{lang}]: two options are the same")
                if not str(q.get("q", {}).get(lang, "")).strip():
                    errors.append(f"{at} [{lang}]: empty question")
            a = q.get("answer")
            if not isinstance(a, int) or not sizes or not 0 <= a < min(sizes):
                errors.append(f"{at}: answer must be the index (from 0) of the right option")
            if set(q.get("fact", {})) - langs:
                errors.append(f"{at}: fact has a language the question lacks")
    for e in errors:
        print("ERROR:", e)
    total = sum(len(s.get("questions", [])) for s in data.get("sets", []))
    print(f"{len(data.get('sets', []))} sets, {total} questions, {len(errors)} errors")
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
