#!/usr/bin/env python3
"""Build the India calendar profile (calendar_in.json) on top of the existing Ordo files.

The Liturgical Calendar API used by build_ordo.py has no national calendar for India, so this
script derives one. It starts from calendar_general_sunday.json, because India keeps Epiphany
(the Sunday from 2 to 8 January), the Ascension and Corpus Christi on Sunday, and adds the
proper celebrations of the Latin Church in India.

Source of the proper list: "Liturgical Calendar - 2025 India", published by the Conference of
Catholic Bishops of India (CCBI) Commission for Liturgy (catholicconnect.in), checked against
gcatholic.org/calendar/2026/IN-en. Bl. Rani Maria is not in the CCBI national calendar, so she
is left out. St Teresa of Calcutta (5 Sep) is already an optional memorial in the general
calendar data, as in India.

Readings come from the Indian lectionary list that build_ordo.py already uses (its "IN …"
days, references only). Names are written in all nine app languages.

Run after build_ordo.py and build_names.py (both rewrite the files this script extends):
    python3 tools/liturgy/build_ordo_india.py
"""

from __future__ import annotations

import json
import sys
from datetime import date, timedelta
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import build_ordo as bo  # noqa: E402

OUT = bo.OUT_DIR
LANGS = ["en", "fr", "it", "de", "es", "pt", "nl", "pl", "ta"]

SOLEMNITY, MEMORIAL, OPTIONAL, COMMEMORATION = 6, 3, 2, 1

# key: (MMDD, grade, colour, Indian lectionary day, replaces general key or None)
PROPER = {
    "InStDevasahayam": ("0114", OPTIONAL, "red", "IN Saint Devasahayam Pillai, martyr", None),
    "InStJosephVaz": ("0116", OPTIONAL, "white", "IN Saint Joseph Vaz, priest", None),
    "InStJohnDeBritto": ("0204", MEMORIAL, "red", "IN Saint John de Brito, priest and martyr", None),
    "InStGonsaloGarcia": ("0207", MEMORIAL, "red", "IN Saint Gonsalo Garcia, martyr", None),
    "InStKuriakoseChavara": ("0218", OPTIONAL, "white", "IN Saint Kuriakose Elias Chavara, priest", None),
    "InStMariamThresia": ("0608", OPTIONAL, "white", "IN Blessed Maria Theresa Chiramel, virgin", None),
    "InStThomasAp": ("0703", SOLEMNITY, "red", "IN Saint Thomas the Apostle", "StThomasAp"),
    "InStAlphonsa": ("0728", MEMORIAL, "white",
                     "IN Saint Alphonsa of the Immaculate Conception (Alphonsa Muttathupadathu), virgin", None),
    "InStEuphrasia": ("0830", OPTIONAL, "white", "IN Saint Euphrasia, virgin", None),
    "InBlAugustineThevarparambil": ("1016", OPTIONAL, "white", "IN Blessed Augustine Thevarparambil, priest", None),
    "InStFrancisXavier": ("1203", SOLEMNITY, "white", "IN Saint Francis Xavier, priest", "StFrancisXavier"),
}

# Names. The two raised celebrations reuse the general calendar's wording in every language.
NAMES = {
    "InStDevasahayam": dict(
        en="Saint Devasahayam, Martyr", fr="Saint Devasahayam, martyr", it="San Devasahayam, martire",
        de="Hl. Devasahayam, Märtyrer", es="San Devasahayam, mártir", pt="São Devasahayam, mártir",
        nl="H. Devasahayam, martelaar", pl="Święty Devasahayam, męczennik", ta="புனித தேவசகாயம், மறைசாட்சி"),
    "InStJosephVaz": dict(
        en="Saint Joseph Vaz, Priest", fr="Saint Joseph Vaz, prêtre", it="San Giuseppe Vaz, sacerdote",
        de="Hl. Joseph Vaz, Priester", es="San José Vaz, presbítero", pt="São José Vaz, presbítero",
        nl="H. Jozef Vaz, priester", pl="Święty Józef Vaz, kapłan", ta="புனித யோசேப்பு வாஸ், குரு"),
    "InStJohnDeBritto": dict(
        en="Saint John de Britto, Priest and Martyr", fr="Saint Jean de Britto, prêtre et martyr",
        it="San Giovanni de Britto, sacerdote e martire", de="Hl. Johannes de Britto, Priester und Märtyrer",
        es="San Juan de Brito, presbítero y mártir", pt="São João de Brito, presbítero e mártir",
        nl="H. Johannes de Britto, priester en martelaar", pl="Święty Jan de Britto, kapłan i męczennik",
        ta="புனித அருளானந்தர் (ஜான் தெ பிரிட்டோ), குரு, மறைசாட்சி"),
    "InStGonsaloGarcia": dict(
        en="Saint Gonsalo Garcia, Religious and Martyr", fr="Saint Gonsalo Garcia, religieux et martyr",
        it="San Gonsalo Garcia, religioso e martire", de="Hl. Gonsalo Garcia, Ordensmann und Märtyrer",
        es="San Gonzalo García, religioso y mártir", pt="São Gonçalo Garcia, religioso e mártir",
        nl="H. Gonsalo Garcia, kloosterling en martelaar", pl="Święty Gonsalo Garcia, zakonnik i męczennik",
        ta="புனித கொன்சாலோ கார்சியா, துறவி, மறைசாட்சி"),
    "InStKuriakoseChavara": dict(
        en="Saint Kuriakose Elias Chavara, Priest", fr="Saint Kuriakose Elias Chavara, prêtre",
        it="San Ciriaco Elia Chavara, sacerdote", de="Hl. Kuriakose Elias Chavara, Priester",
        es="San Ciriaco Elías Chavara, presbítero", pt="São Ciríaco Elias Chavara, presbítero",
        nl="H. Kuriakose Elias Chavara, priester", pl="Święty Cyriak Eliasz Chavara, kapłan",
        ta="புனித குரியாக்கோஸ் எலியாஸ் சாவரா, குரு"),
    "InStMariamThresia": dict(
        en="Saint Mariam Thresia Chiramel Mankidiyan, Virgin",
        fr="Sainte Mariam Thresia Chiramel Mankidiyan, vierge",
        it="Santa Maria Teresa Chiramel Mankidiyan, vergine",
        de="Hl. Mariam Thresia Chiramel Mankidiyan, Jungfrau",
        es="Santa María Teresa Chiramel Mankidiyan, virgen",
        pt="Santa Maria Teresa Chiramel Mankidiyan, virgem",
        nl="H. Mariam Thresia Chiramel Mankidiyan, maagd",
        pl="Święta Maria Teresa Chiramel Mankidiyan, dziewica",
        ta="புனித மரியம் திரேசியா, கன்னியர்"),
    "InStAlphonsa": dict(
        en="Saint Alphonsa of the Immaculate Conception, Virgin",
        fr="Sainte Alphonsa de l'Immaculée Conception, vierge",
        it="Sant'Alfonsa dell'Immacolata Concezione, vergine",
        de="Hl. Alphonsa von der Unbefleckten Empfängnis, Jungfrau",
        es="Santa Alfonsa de la Inmaculada Concepción, virgen",
        pt="Santa Afonsa da Imaculada Conceição, virgem",
        nl="H. Alphonsa van de Onbevlekte Ontvangenis, maagd",
        pl="Święta Alfonsa od Niepokalanego Poczęcia, dziewica",
        ta="புனித அல்போன்சா, கன்னியர்"),
    "InStEuphrasia": dict(
        en="Saint Euphrasia Eluvathingal, Virgin", fr="Sainte Euphrasie Eluvathingal, vierge",
        it="Santa Eufrasia Eluvathingal, vergine", de="Hl. Euphrasia Eluvathingal, Jungfrau",
        es="Santa Eufrasia Eluvathingal, virgen", pt="Santa Eufrásia Eluvathingal, virgem",
        nl="H. Euphrasia Eluvathingal, maagd", pl="Święta Eufrazja Eluvathingal, dziewica",
        ta="புனித யூப்ரேசியா, கன்னியர்"),
    "InBlAugustineThevarparambil": dict(
        en="Blessed Augustine Thevarparambil, Priest", fr="Bienheureux Augustin Thevarparambil, prêtre",
        it="Beato Agostino Thevarparambil, sacerdote", de="Sel. Augustinus Thevarparambil, Priester",
        es="Beato Agustín Thevarparambil, presbítero", pt="Beato Agostinho Thevarparambil, presbítero",
        nl="Z. Augustinus Thevarparambil, priester", pl="Błogosławiony Augustyn Thevarparambil, kapłan",
        ta="முத்திப்பேறு பெற்ற அகுஸ்தீன் தேவர்பரம்பில், குரு"),
}


def lectionary_entry(tamil, tid: str) -> dict:
    """Readings for one Indian proper day, built the way build_ordo.py builds sanctoral days."""
    rows = tamil[tid]
    entry = {"cycles": {"*": bo.build_readings(rows)}}
    if not entry["cycles"]["*"]:
        del entry["cycles"]["*"]
    commons = bo.commons_pointer(rows)
    if commons:
        entry["commons"] = commons
    replaces = sorted({r["kind"] for c in entry["cycles"].values() for r in c if r.pop("proper", False)})
    if "GOSPEL" in replaces:
        replaces.append("ACCLAMATION")
    if replaces:
        entry["replaces"] = replaces
    entry["source_day"] = tid
    return entry


def place(days: dict, y: int, key: str, mmdd: str, grade: int, colour: str, replaces: str | None, log: list):
    """Add one proper celebration to a year, following the table of liturgical days."""
    d = date(y, int(mmdd[:2]), int(mmdd[2:]))
    if grade == SOLEMNITY:
        # A proper solemnity outranks Sundays in Ordinary Time and feasts, but yields to the
        # Sundays of Advent, Lent and Easter, the Triduum and higher solemnities (grade 7):
        # it then moves to the next day that is not itself impeded.
        while True:
            day = days[d.strftime("%m%d")]
            top = max(e[1] for e in day["e"])
            if top < 6:
                break
            log.append(f"{y}: {key} moved from {d} ({day['e'][0][0]})")
            d += timedelta(days=1)
        day = days[d.strftime("%m%d")]
        first = day["e"][0]
        day["e"] = [[key, SOLEMNITY, colour, first[3], first[4]]]
        return
    day = days[mmdd]
    events = [e for e in day["e"] if e[0] != replaces]
    top = max((e[1] for e in events), default=0)
    season = events[0][3] if events else ""
    week = events[0][4] if events else 0
    if top >= 4 or (top >= MEMORIAL and grade == OPTIONAL):
        log.append(f"{y}: {key} not kept on {d} ({events[0][0]})")
        return
    if top >= MEMORIAL and grade == MEMORIAL:
        raise SystemExit(f"{y}: {key} meets another memorial on {d}: {events}")
    if season == "LENT":
        # In Lent a memorial is only commemorated, beside the weekday (as LitCal records it).
        day["e"] = events + [[key, COMMEMORATION, colour, season, week]]
        return
    if grade == MEMORIAL:
        # An obligatory memorial takes the place of the weekday and of the Saturday of Our Lady.
        events = [e for e in events if e[1] > 0 and not e[0].startswith("SatMemBVM")]
        day["e"] = [[key, MEMORIAL, colour, season, week]] + events
    else:
        day["e"] = events + [[key, OPTIONAL, colour, season, week]]


def main() -> None:
    base = json.loads((OUT / "calendar_general_sunday.json").read_text())
    years = json.loads(json.dumps(base["years"]))  # deep copy
    log: list[str] = []
    for y, days in years.items():
        for key, (mmdd, grade, colour, _, replaces) in PROPER.items():
            if replaces:
                for day in days.values():
                    day["e"] = [e for e in day["e"] if e[0] != replaces] or day["e"]
            place(days, int(y), key, mmdd, grade, colour, replaces, log)
    doc = {
        "profile": "in",
        "source": base["source"] + "; India proper: CCBI Liturgical Calendar (catholicconnect.in), "
                                   "applied by tools/liturgy/build_ordo_india.py",
        "years": years,
    }
    (OUT / "calendar_in.json").write_text(json.dumps(doc, ensure_ascii=False, separators=(",", ":")))

    tamil = bo.load_tamil_from_cache()
    lect = json.loads((OUT / "lectionary.json").read_text())
    for key, (_, _, _, tid, _) in PROPER.items():
        lect["events"][key] = lectionary_entry(tamil, tid)
    (OUT / "lectionary.json").write_text(json.dumps(lect, ensure_ascii=False, separators=(",", ":")))

    for lang in LANGS:
        path = OUT / f"names_{lang}.json"
        names = json.loads(path.read_text())
        for key in PROPER:
            general = PROPER[key][4]
            names[key] = names[general] if general else NAMES[key][lang]
        path.write_text(json.dumps(names, ensure_ascii=False, separators=(",", ":")))

    print(f"calendar_in.json: {len(years)} years; lectionary + names for {len(PROPER)} India days")
    print("\n".join(log))


if __name__ == "__main__":
    main()
