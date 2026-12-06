# Striver A2Z DSA — Round 3

Re-solving the whole Striver A2Z sheet, starting with DP. One folder per topic, one file per problem: `dp/L03_frog_jump_with_k_distances.cpp`.

**Progress: {{TOTAL}}**

| Topic | Folder | Solved | |
|---|---|---|---|
{{TABLE}}

## LLD (low-level design)

Design questions live in [`lld/`](lld/), one folder each, with a notes page and runnable Java. See [lld/README.md](lld/README.md) for the list.

## Daily workflow

```bash
python3 a2z.py next dp          # creates the next DP lesson file (with link + header), updates READMEs
# solve it on LeetCode, paste your accepted code into the file
git add -A && git commit -m "dp: L03 frog jump k" && git push
```

Other commands:

```bash
python3 a2z.py new graphs 12    # a specific lesson
python3 a2z.py list dp          # ✅ / ⬜ for every DP lesson
python3 a2z.py sync             # rebuild READMEs (run after adding/renaming files by hand)
echo java > .a2z-lang           # change default language (cpp | java | py | js | go)
```

`index.html` is the tracker (30-day plan, today's list, ★ revise, notes). Open it locally, or turn on GitHub Pages for this repo to get it at a URL.

Theory and video lessons are left out; only problems are listed. 🔒 = LeetCode Premium. GFG links open the closest GeeksforGeeks problem.
