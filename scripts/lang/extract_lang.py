#!/usr/bin/env python3
"""Collect Codex UI text from the Java sources into en_us.json and check the translations.

Text is marked in code with T.s / T.f / T.n (client) and Tr.m / Tr.c / Tr.put (shared). The key is
derived from the English text with the same rule as net.vg.codex.advancement.Tr#key.

  python3 scripts/lang/extract_lang.py          # rewrite en_us.json, report missing/stale keys per language
  python3 scripts/lang/extract_lang.py --check  # no writes; exit 1 on collisions, missing keys or format mismatches
"""
import glob, json, os, re, sys
from collections import Counter, OrderedDict

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
LANG = os.path.join(ROOT, 'common/src/main/resources/assets/codex/lang')
SOURCES = ['common/src/main/java', 'common/src/client/java', 'gradle/compat']
STR = r'"((?:[^"\\]|\\.)*)"'
PATTERNS = [
    re.compile(r'\bT\.(?:s|f)\(\s*' + STR),
    re.compile(r'\bTr\.(?:m|c)\(\s*' + STR),
    re.compile(r'\bT\.n\([^,]+,\s*' + STR + r'\s*,\s*' + STR),
    re.compile(r'\bTr\.put\([^,]+,\s*"[a-z_]+",\s*' + STR),
]
FMT = re.compile(r'%(?:\d+\$)?[A-Za-z%]')


def nargs(s):
    """Arguments a pattern uses; '%s %s' and '%2$s %1$s' both use two."""
    pos = [int(m) for m in re.findall(r'%(\d+)\$[sd]', s)]
    return max(pos) if pos else len(re.findall(r'%[sd]', s))


def key(english):
    s = re.sub(r'%(\d+\$)?[sd]', ' x ', english).replace('+', ' plus ').replace('<', ' lt ').replace('>', ' gt ').lower()
    out = []
    for c in s:
        if 'a' <= c <= 'z' or '0' <= c <= '9':
            out.append(c)
        elif out and out[-1] != '_':
            out.append('_')
    k = ''.join(out)[:48].rstrip('_')
    letters = [c for c in english if c.isalpha()]
    if len(letters) > 1 and all(c.isupper() for c in letters): k += '_caps'
    return 'codex.ui.' + k


def unescape(s):
    return json.loads('"' + s + '"')


def collect():
    found = OrderedDict()
    for base in SOURCES:
        for path in sorted(glob.glob(os.path.join(ROOT, base, '**/*.java'), recursive=True)):
            text = open(path, encoding='utf-8').read()
            for pattern in PATTERNS:
                for m in pattern.finditer(text):
                    for g in m.groups():
                        if g is not None:
                            found.setdefault(unescape(g), os.path.relpath(path, ROOT))
    return found


def main():
    check = '--check' in sys.argv
    found = collect()
    keys, errors = OrderedDict(), 0
    for english, where in found.items():
        k = key(english)
        if k in keys and keys[k] != english:
            print(f'COLLISION {k}: {keys[k]!r} vs {english!r} ({where})'); errors += 1
        keys[k] = english
    en_path = os.path.join(LANG, 'en_us.json')
    en = json.load(open(en_path, encoding='utf-8'))
    fixed = OrderedDict((k, v) for k, v in en.items() if not k.startswith('codex.ui.'))
    for k in sorted(keys): fixed[k] = keys[k]
    if not check:
        with open(en_path, 'w', encoding='utf-8') as f:
            json.dump(fixed, f, ensure_ascii=False, indent=2); f.write('\n')
    elif fixed != en:
        print('en_us.json is out of date'); errors += 1
    for path in sorted(glob.glob(os.path.join(LANG, '*.json'))):
        lang = os.path.basename(path)[:-5]
        if lang == 'en_us': continue
        tr = json.load(open(path, encoding='utf-8'))
        missing = [k for k in fixed if k not in tr]; stale = [k for k in tr if k not in fixed]
        bad = [k for k in fixed if k in tr and nargs(fixed[k]) != nargs(tr[k])]
        for k in bad: print(f'{lang}: format mismatch {k}: {fixed[k]!r} vs {tr[k]!r}')
        print(f'{lang}: {len(tr)} keys, {len(missing)} missing, {len(stale)} stale, {len(bad)} format errors')
        errors += len(missing) + len(bad)
    print(f'{len(keys)} codex.ui keys, errors: {errors}')
    return 1 if errors and check else 0


if __name__ == '__main__':
    sys.exit(main())
