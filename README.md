# Striver A2Z DSA — Round 3

Re-solving the whole Striver A2Z sheet, starting with DP. One folder per topic, one file per problem: `dp/L03_frog_jump_with_k_distances.cpp`.

**Progress: 0 / 452**

| Topic | Folder | Solved | |
|---|---|---|---|
| [Beginner Problems](basics/) | `basics/` | 0 / 60 | ░░░░░░░░░░ |
| [Sorting](sorting/) | `sorting/` | 0 / 7 | ░░░░░░░░░░ |
| [Arrays](arrays/) | `arrays/` | 0 / 32 | ░░░░░░░░░░ |
| [Hashing](hashing/) | `hashing/` | 0 / 5 | ░░░░░░░░░░ |
| [Binary Search](binary-search/) | `binary-search/` | 0 / 32 | ░░░░░░░░░░ |
| [Strings (Basic and Medium)](strings-basic/) | `strings-basic/` | 0 / 7 | ░░░░░░░░░░ |
| [Recursion](recursion/) | `recursion/` | 0 / 21 | ░░░░░░░░░░ |
| [Linked-List](linked-list/) | `linked-list/` | 0 / 43 | ░░░░░░░░░░ |
| [Bit Manipulation](bit-manipulation/) | `bit-manipulation/` | 0 / 13 | ░░░░░░░░░░ |
| [Greedy Algorithms](greedy/) | `greedy/` | 0 / 14 | ░░░░░░░░░░ |
| [Sliding Window / 2 Pointer](sliding-window/) | `sliding-window/` | 0 / 12 | ░░░░░░░░░░ |
| [Stack / Queues](stack-queue/) | `stack-queue/` | 0 / 30 | ░░░░░░░░░░ |
| [Binary Trees](binary-trees/) | `binary-trees/` | 0 / 30 | ░░░░░░░░░░ |
| [Binary Search Trees](bst/) | `bst/` | 0 / 14 | ░░░░░░░░░░ |
| [Heaps](heaps/) | `heaps/` | 0 / 19 | ░░░░░░░░░░ |
| [Graphs](graphs/) | `graphs/` | 0 / 44 | ░░░░░░░░░░ |
| [Dynamic Programming](dp/) | `dp/` | 0 / 52 | ░░░░░░░░░░ |
| [Tries](tries/) | `tries/` | 0 / 6 | ░░░░░░░░░░ |
| [Strings (Advanced Algo)](strings-advanced/) | `strings-advanced/` | 0 / 8 | ░░░░░░░░░░ |
| [Maths](maths/) | `maths/` | 0 / 3 | ░░░░░░░░░░ |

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
