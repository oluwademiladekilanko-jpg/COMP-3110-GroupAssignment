# Our dataset

This folder has 5 pairs of file versions and 137 line mappings (26 of them are `-1`). The whole group
went through the mappings and agreed on all of them.

Each pair has an old file `X_1`, a new file `X_2`, and an `X.xml` file with the expected mappings, in the
same format as the professor's dataset:

```xml
<TEST NAME="TEST3" FILE="OptionGroup.java">
  <VERSION NUMBER="1" CHECKED="TRUE"> ... the tracked lines, mapped to themselves ... </VERSION>
  <VERSION NUMBER="2" CHECKED="TRUE">
     <LOCATION ORIG="84" NEW="101" />   <!-- setSelected moved below setRequired -->
  </VERSION>
</TEST>
```

`ORIG` is the line number in `X_1` and `NEW` is where that line ended up in `X_2` (both start at 1).
`-1` means the line isn't in the new file anymore. We left a short comment next to every mapping saying
why we chose it.

| Pair | Where it's from | Lines (old/new) | Mappings | -1 | What changed |
|---|---|---|---|---|---|
| Calculator (Java) | we wrote it | 39 / 37 | 21 | 6 | renamed parameters, new comments, two methods swapped, two statements merged, a method deleted, a print line split in two |
| Library (Java) | we wrote it | 34 / 74 | 19 | 5 | new imports and fields, a field and its getter deleted, constructor changed, two assignments moved into a new method, edited lines |
| OptionGroup (Java) | Apache Commons CLI | 173 / 155 | 33 | 0 | methods reordered, opening braces moved onto the declaration line, two-line Javadoc comments joined into one, an edited condition |
| OptionValidator (Java) | Apache Commons CLI | 83 / 137 | 30 | 2 | lots of lines added near the top (later lines move down by up to 61), edited statements, a rewritten loop, deleted lines |
| compat (Python) | psf/requests | 81 / 63 | 34 | 13 | the Python 2 branch deleted, the Python 3 branch un-indented, a block moved up, some lines that appear twice (only one copy is kept), a reworded docstring |

## Where the real-world files come from

| Pair | Repository and file | Old version (`_1`) | New version (`_2`) |
|---|---|---|---|
| OptionGroup | https://github.com/apache/commons-cli, `src/main/java/org/apache/commons/cli/OptionGroup.java` | `2b026b24d9965586b3c13d4b48f191970de2c770` | `4e8b3a2584ddac7411e20cdaca75b160787d7fa9` (the "Clean ups." and "Sort members." commits) |
| OptionValidator | https://github.com/apache/commons-cli, `src/main/java/org/apache/commons/cli/OptionValidator.java` | `2bf6522bbfafb2cb08dd3903cdf53abcb7681147` | `19fb139a8b7ca101eceb442789d68f686e94c3d2` (CLI-322, adds '-' as an option character) |
| compat | https://github.com/psf/requests, `requests/compat.py` | `79f60274f7e461b8fd2f579e741f748438d7eadb` | `8bce583b9547c7b82d44c8e97f37cf9a16cbe758` ("Farewell, sweet Concorde!", which removed Python 2 support) |

Both projects use the Apache License 2.0, which allows copying their files. We copied them without
changing anything, and `THIRD-PARTY-LICENSE.txt` has a copy of the license and the notices both
projects ask to be kept with their files.

## Why we picked these

We wrote Calculator and Library ourselves so that every kind of change from the project description
shows up at least once. For the other three we wanted changes made by real developers: one commit that
reorders methods, one feature change that adds a lot of lines, and one big deletion where the remaining
code gets un-indented. `compat.py` also gives us a second language (Python), and it has duplicated lines,
which are hard to track.

## How we decided the mappings

We decided each mapping by reading the two versions side by side (we didn't use a tool for this), and
then the whole group checked every mapping and agreed on it. The rules we followed:

1. If a line still does the same job, it maps to its new position, even if its text was edited.
2. If a line gets split into several lines, it maps to the first piece. The professor's dataset does the
   same thing.
3. If one statement that was spread over several lines gets joined into a single line, every piece maps
   to that line (like the DoubleCache test in the professor's dataset). If two separate statements get
   combined (Calculator lines 12 and 13), the one doing the calculation maps to the new line and the
   other one maps to `-1`.
4. If the statement is gone, the line maps to `-1`.
5. If we couldn't honestly tell where a line went (for example a `<p>` tag that ended up between two
   different paragraphs), we didn't track it.
