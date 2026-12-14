#!/usr/bin/env python3
"""Checks tools/data/burhan_fa.json (output of extract_burhan_fa.py)."""
import json, os, re, sys
p = os.path.join(os.path.dirname(os.path.abspath(__file__)), "data", "burhan_fa.json")
d = json.load(open(p, encoding="utf-8"))
rows = d["rows"]
assert d["source"]["url"].startswith("https://www.ghaemiyeh.com/"), "source credit missing"
assert rows, "no rows"
seen = set()
for r in rows:
    k = (r["surah"], r["block_index"], r["num_global"], r["num_local"])
    assert k not in seen, f"duplicate {k}"
    seen.add(k)
    t = r["text"]
    assert t and t == t.strip(), k
    assert not re.search(r"<[^>]+>", t), f"html left {k}"
    assert not re.search(r"\(\s*\d+\s*\)", t), f"footnote mark left {k}"
    assert not re.match(r"^\s*\d+\s*\)\s*\[", t), f"footnote line {k}"
# al-Fatiha: every Arabic narration has its translation (checked by hand: 51/51)
assert d["stats"]["1"]["aligned"] == d["stats"]["1"]["arabic"] == 51, d["stats"]["1"]
f1 = [r for r in rows if r["surah"] == 1]
assert f1[0]["num_global"] == 256 and f1[0]["text"].startswith("علی بن ابراهیم بن هاشم"), f1[0]["text"][:40]
assert f1[12]["num_global"] == 268 and f1[12]["text"].startswith("محمد بن یعقوب"), f1[12]["text"][:40]
print("burhan_fa ok:", len(rows), "rows;", json.dumps(d["stats"], ensure_ascii=False))
