# New line-tracking dataset

Five pairs of file versions with **137 manually verified line mappings** (26 of them to `-1`).
Each pair `X_1.ext` (old) / `X_2.ext` (new) has a ground-truth file `X.xml` in the instructor's format:

```xml
<TEST NAME="TEST3" FILE="OptionGroup.java">
  <VERSION NUMBER="1" CHECKED="TRUE"> ... tracked lines mapped to themselves ... </VERSION>
  <VERSION NUMBER="2" CHECKED="TRUE">
     <LOCATION ORIG="84" NEW="101" />   <!-- setSelected moved below setRequired -->
  </VERSION>
</TEST>
```

`ORIG` is a line in `X_1`, `NEW` is the corresponding line in `X_2` (one-based), `-1` means the line has
no counterpart. Every mapping carries an XML comment giving the reason.

| Pair | Source | Lines (old/new) | Mappings | To -1 | Change types |
|---|---|---|---|---|---|
| Calculator (Java) | written by the group | 39 / 37 | 21 | 6 | renamed parameters, added comments, reordered methods, two statements merged, deleted method, split line |
| Library (Java) | written by the group | 34 / 74 | 19 | 5 | added imports/fields, deleted field and getter, changed constructor, statements moved to a new method, edited lines |
| OptionGroup (Java) | Apache Commons CLI | 173 / 155 | 33 | 0 | methods reordered ("Sort members"), braces joined onto declarations, two-line Javadoc merged into one, edited condition |
| OptionValidator (Java) | Apache Commons CLI | 83 / 137 | 30 | 2 | many lines added above (lines shift by up to 56), edited statements, loop rewritten, deleted lines |
| compat (Python) | psf/requests | 81 / 63 | 34 | 13 | Python 2 branch deleted, Python 3 branch dedented, block moved up, duplicated lines (only one copy survives), reworded docstring |

## Where the real-world pairs come from

| Pair | Repository | Old version (`_1`) | New version (`_2`) |
|---|---|---|---|
| OptionGroup | https://github.com/apache/commons-cli, `src/main/java/org/apache/commons/cli/OptionGroup.java` | `2b026b24d9965586b3c13d4b48f191970de2c770` | `4e8b3a2584ddac7411e20cdaca75b160787d7fa9` (commits "Clean ups." and "Sort members.") |
| OptionValidator | https://github.com/apache/commons-cli, `src/main/java/org/apache/commons/cli/OptionValidator.java` | `2bf6522bbfafb2cb08dd3903cdf53abcb7681147` | `19fb139a8b7ca101eceb442789d68f686e94c3d2` (CLI-322: add '-' as an option char) |
| compat | https://github.com/psf/requests, `requests/compat.py` | `79f60274f7e461b8fd2f579e741f748438d7eadb` | `8bce583b9547c7b82d44c8e97f37cf9a16cbe758` ("Farewell, sweet Concorde!", Python 2 support removed) |

Both projects are licensed under the Apache License 2.0; the files are included unchanged for research use.

## Why these pairs

- The two hand-written pairs make sure every change type in the project brief appears at least once.
- The three real-world pairs contain edits made by real developers: a reordering commit, a feature
  change that adds many lines, and a large deletion with dedenting. `compat.py` also adds a second
  language (Python) and contains duplicated lines, which are hard to track.

## How the expected mappings were decided

Mappings were decided by reading the two versions side by side, not by running a tool. Rules:

1. A line that keeps its role maps to its new position even if its text was edited.
2. A line split into several lines maps to the first fragment (same convention as the provided benchmark).
3. When a statement spread over several lines is joined into one line, every fragment maps to the joined
   line (as in the benchmark's DoubleCache test). When two separate statements are combined
   (Calculator lines 12-13), the one holding the computation maps to the new line and the other to `-1`.
4. A line whose statement no longer exists maps to `-1`.
5. Lines whose correspondence is genuinely ambiguous (for example a `<p>` tag that moved between two
   paragraphs) are not tracked.
