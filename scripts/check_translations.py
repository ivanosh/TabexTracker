#!/usr/bin/env python3
"""Checks every values-* locale against the default `values/strings.xml`
and Play listing texts against store limits.

Locales: same string/plural/array names, same array item counts, same
format placeholders per string (and per plural item), no unescaped
apostrophes. Listings: title <= 30, short description <= 80, full
description <= 4000 characters; every listing has release notes (<= 500).
No drug brand (Tabex) in app strings or in listing titles/short descriptions.

Usage: python3 scripts/check_translations.py
"""
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "androidApp/src/main/res"
PLAY = ROOT / "androidApp/src/main/play"
PLACEHOLDER = re.compile(r"%(?:\d+\$)?[-#+ 0,(]*\d*(?:\.\d+)?[a-zA-Z%]")
LIMITS = {"title.txt": 30, "short-description.txt": 80, "full-description.txt": 4000}
# Brand names must not appear in the app or in the listing name/short description
# (Play "Inaccurate Health Apps Declaration"); only the full description may name them.
BRAND = re.compile(r"tabex|табекс", re.IGNORECASE)
# Play store listing language codes verified against Google's list
# (support.google.com/googleplay/android-developer/answer/9844778).
# Play is strict: e.g. it rejects bg-BG and needs bg.
PLAY_CODES = {
    "en-GB", "en-CA", "ru-RU", "uk", "kk", "pl-PL", "bg", "sr", "de-DE",
    "cs-CZ", "ro", "it-IT", "es-ES", "fr-FR", "fr-CA", "pt-PT", "nl-NL",
}
REQUIRED_QUANTITIES = {
    # CLDR integer categories that actually occur; "other" is always required.
    "uk": {"one", "few", "many"}, "ru": {"one", "few", "many"}, "pl": {"one", "few", "many"},
    "cs": {"one", "few"}, "ro": {"one", "few"}, "sr": {"one", "few"}, "b+sr+Latn": {"one", "few"},
    "b+sr+Latn+ME": {"one", "few"},
}


def raw_text(el):
    return "".join(el.itertext())


def load(path):
    root = ET.parse(path).getroot()
    strings, plurals, arrays = {}, {}, {}
    for el in root:
        name = el.get("name")
        if el.tag == "string":
            strings[name] = raw_text(el)
        elif el.tag == "plurals":
            plurals[name] = {i.get("quantity"): raw_text(i) for i in el}
        elif el.tag == "string-array":
            arrays[name] = [raw_text(i) for i in el]
    return strings, plurals, arrays


def placeholders(text):
    return sorted(PLACEHOLDER.findall(text))


def unescaped_apostrophe(text):
    return re.search(r"(?<!\\)'", text) is not None


def check_locales():
    errors = []
    base_s, base_p, base_a = load(RES / "values/strings.xml")
    locales = sorted(d for d in RES.iterdir() if d.name.startswith("values-") and (d / "strings.xml").exists())
    for d in locales:
        code = d.name[len("values-"):]
        s, p, a = load(d / "strings.xml")
        def err(msg):
            errors.append(f"[{code}] {msg}")
        for kind, base, loc in (("string", base_s, s), ("plurals", base_p, p), ("array", base_a, a)):
            for n in sorted(set(base) - set(loc)):
                err(f"missing {kind} {n}")
            for n in sorted(set(loc) - set(base)):
                err(f"extra {kind} {n}")
        for n, text in s.items():
            if BRAND.search(text):
                err(f"drug brand in string {n}")
            if n in base_s and placeholders(text) != placeholders(base_s[n]):
                err(f"placeholders differ in {n}: {placeholders(text)} vs {placeholders(base_s[n])}")
            if unescaped_apostrophe(text):
                err(f"unescaped apostrophe in {n}")
        for n, items in p.items():
            if n not in base_p:
                continue
            want = placeholders(next(iter(base_p[n].values())))
            if "other" not in items:
                err(f"plurals {n} has no 'other'")
            missing_q = REQUIRED_QUANTITIES.get(code, {"one"}) - set(items)
            if missing_q:
                err(f"plurals {n} missing quantities {sorted(missing_q)}")
            for q, text in items.items():
                if placeholders(text) != want:
                    err(f"placeholders differ in {n}[{q}]")
                if unescaped_apostrophe(text):
                    err(f"unescaped apostrophe in {n}[{q}]")
        for n, items in a.items():
            if n not in base_a:
                continue
            if len(items) != len(base_a[n]):
                err(f"array {n} has {len(items)} items, expected {len(base_a[n])}")
            for i, text in enumerate(items):
                if unescaped_apostrophe(text):
                    err(f"unescaped apostrophe in {n}[{i}]")
    print(f"Checked {len(locales)} locales against values/ "
          f"({len(base_s)} strings, {len(base_p)} plurals, {len(base_a)} arrays)")
    return errors


def check_listings():
    errors = []
    listings = sorted(d for d in (PLAY / "listings").iterdir() if d.is_dir())
    for kind in ("listings", "release-notes"):
        for d in sorted((PLAY / kind).iterdir()):
            if d.is_dir() and d.name not in PLAY_CODES:
                errors.append(f"[{kind}/{d.name}] not a known Play listing language code")
    for d in listings:
        for name, limit in LIMITS.items():
            f = d / name
            if not f.exists():
                errors.append(f"[listing {d.name}] missing {name}")
                continue
            text = f.read_text(encoding="utf-8").rstrip("\n")
            n = len(text)
            if name != "full-description.txt" and BRAND.search(text):
                errors.append(f"[listing {d.name}] drug brand in {name}")
            print(f"  {d.name:6} {name:22} {n:5}/{limit}")
            if n > limit:
                errors.append(f"[listing {d.name}] {name} is {n} chars, limit {limit}")
        notes = PLAY / "release-notes" / d.name / "alpha.txt"
        if not notes.exists():
            errors.append(f"[listing {d.name}] missing release-notes/{d.name}/alpha.txt")
        elif len(notes.read_text(encoding="utf-8").strip()) > 500:
            errors.append(f"[listing {d.name}] release notes exceed 500 chars")
    return errors


def main():
    errors = check_locales() + check_listings()
    for e in errors:
        print("ERROR", e)
    print("OK" if not errors else f"{len(errors)} error(s)")
    sys.exit(1 if errors else 0)


if __name__ == "__main__":
    main()
