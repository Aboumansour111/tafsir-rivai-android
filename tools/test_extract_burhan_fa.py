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
# volumes 2-9: positional alignment for blocks without numbers (surah 4 on)
assert len(rows) >= 3900, len(rows)
assert {r["surah"] for r in rows} >= set(range(1, 10)), "volumes 2-3 surahs missing"
assert all(1 <= r["surah"] <= 114 for r in rows)
assert all(r["num_global"] is not None or r["num_local"] >= 1 for r in rows)
# vol 9 fix (2026-12-14): sub-chapter titles not glued to a narration; checked by hand:
# surah 97 narr. 1-15 (Arabic data stops at 15 of 32) and surah 98 (one «11-» line)
assert not any(r["surah"] >= 88 and re.search(r"فصلی (?:در|درباره) ", r["text"]) for r in rows)
assert d["stats"]["97"]["aligned"] == 15 and d["stats"]["98"]["aligned"] == 25, (d["stats"]["97"], d["stats"]["98"])
s114 = {r["num_local"]: r["text"] for r in rows if r["surah"] == 114}
assert s114[5].startswith("محمّد بن یعقوب، از محمّد بن یحیی") and "داود بن فرقد" in s114[5], s114.get(5, "")[:60]
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import extract_burhan_fa as E  # noqa: E402
assert E.NUM_PAREN.match("11- ابن فارسی در روضة الواعظین") and not E.NUM_PAREN.match("1) [1] - امالی")
assert E.SUB_CHAPTER.match("فصلی درباره حسد و معنای آن")
print("burhan_fa ok:", len(rows), "rows;", json.dumps(d["stats"], ensure_ascii=False))
