# COMP-3110 Group Project: Line Tracking Tool

For our COMP-3110 project we built a tool that tracks lines of code between two versions of a file.
You give it an old file and a new file, and for every line in the old file it tells you which line it
became in the new file, or `-1` if the line was deleted.

The approach is based on LHDiff (Asaduzzaman et al., ICSM 2013). We implemented its steps first, then
looked at where it got things wrong and added a few changes of our own: keeping operators when we
normalize lines, assigning matches globally instead of one line at a time, fixing matches that land on
the second half of a split line, and handling several lines that were merged into one. We also did the
bonus task (finding the commits that introduced bugs).

How accurate it is:

| | Professor's dataset (298 mappings) | Our dataset (446 mappings) |
|---|---|---|
| Exact matching only (our first version) | 31.88% | 46.19% |
| LHDiff as published | 77.52% | 71.97% |
| Our final version | **87.92%** | **78.70%** |

## What you need

Java 17 or newer. Maven is optional, and git is only needed for the bonus part.

## Building

With Maven:

```bash
mvn package        # makes target/lhdiff-1.0.jar
```

Without Maven (Mac, Linux or Git Bash):

```bash
mkdir out
javac -d out $(find src/main/java -name "*.java")
```

Without Maven (Windows PowerShell):

```powershell
mkdir out
javac -d out (Get-ChildItem -Recurse src\main\java -Filter *.java).FullName
```

The commands below assume you built into `out`. If you used Maven, use `-cp target/classes` instead of
`-cp out` (or `java -jar target/lhdiff-1.0.jar old new` for the main tool).

## Running the tool

```bash
java -cp out lhdiff.Main dataset/Calculator_1.java dataset/Calculator_2.java
```

It prints a header and then one line for each line of the old file:

```
Old New
1 1
2 2
3 4
4 5
...
26 -1
```

Line numbers start at 1, and `-1` means the line has no match in the new file. You can run an older
version of the pipeline with `--config`, for example `--config lhdiff` (the list is below).

## Running the evaluation

```bash
java -cp out lhdiff.eval.Evaluator data/eclipseTest dataset
```

This runs the tool on every file pair in both folders, compares the output with the XML files, and
prints the total, correct, incorrect and accuracy for each dataset and for both combined. It also counts
the three kinds of mistakes from Reiss's paper: *change* (mapped to the wrong line), *spurious* (we
mapped a line that was actually deleted) and *eliminate* (we said `-1` but the line still exists).

Options:

- `-v` prints every wrong mapping
- `--config NAME` runs one configuration
- `--compare` runs all of them one after another

Configurations:

- `baseline`: exact matching only (our first version)
- `diff`: LHDiff's normalization plus LCS
- `lhdiff`: LHDiff steps 1 to 5 as published
- `full`: everything, this is the default
- `no-comments`, `no-operators`, `no-global`, `no-refine`, `no-merge`: the full version with one of our
  changes turned off (we used these for the ablation table in the report)

## How it works (short version)

1. Normalize each line: collapse spaces, drop punctuation but keep braces and operators, and remove
   comments at the end of code lines.
2. Match the lines that didn't change using LCS, the same idea Unix diff uses.
3. For each line that's left, pick the 15 most similar candidates with 64-bit SimHash, using the line
   itself and its context (the 4 lines above and below).
4. Score each candidate as 0.6 x Levenshtein similarity of the lines + 0.4 x cosine similarity of their
   contexts. Anything under 0.45 is dropped, and the rest are assigned best score first so each new line
   is only used once.
5. Look for split lines (join up to 8 lines, needs a similarity of 0.85) and merged lines.

Each step has its own class in `src/main/java/lhdiff/`: `Preprocessor`, `DiffDetector`,
`CandidateGenerator`, `ConflictResolver`, `LineSplitDetector` and `LineMergeDetector`, with `SimHash`,
`SimilarityUtil` and `SourceFile` as helpers. `LHDiff` runs everything in order, and `Options` holds the
configurations.

## Tests

The test class is in `src/test`, so compile all of `src`:

```bash
javac -d out $(find src -name "*.java")
java -cp out lhdiff.SelfCheck
```

It should print `23 checks passed, 0 failed`.

## Our dataset

It's in `dataset/`: 16 file pairs with 446 mappings (70 of them are `-1`). We wrote 13 of the pairs
ourselves (Calculator, Library, Classroom, RestaurantOrder, PunchClock, ParkingGarage, PetShelter,
GymMembership, MovieTheater, Inventory, Hotel, VendingMachine and GradeBook), and the other three come
from real commits in Apache Commons CLI and psf/requests (one of them is a Python file). `dataset/README.md` has the commit hashes and the rules we
followed when deciding the mappings. The professor's dataset is in `data/eclipseTest/`.

## Bonus: finding bug-introducing commits

```bash
bash bonus/create_history.sh /tmp/szz-demo
java -cp out lhdiff.szz.BugIntroducingFinder /tmp/szz-demo
java -cp out lhdiff.szz.SzzEvaluation /tmp/szz-demo bonus/ground_truth.tsv
```

The script builds a small git repo with 8 bugs where we know which commit introduced each one. The
finder looks for fix commits (messages with fix, bug, defect, patch or a `#number`), finds the lines each
fix changed, and follows each line back through the history with our tracker until it reaches the commit
where the line was written. Since the tracker ignores moves, indentation and comments, it gets past
commits that only changed formatting, which is usually where `git blame` stops. On the demo repo it finds
the right commit for 6 of the 8 fixes, compared to 2 for `git blame` and 5 for `git blame -w -M`.
On Windows, run the script in Git Bash.

## Folder layout

```
src/main/java/lhdiff/        the line tracker
src/main/java/lhdiff/eval/   evaluation
src/main/java/lhdiff/szz/    bonus part
src/test/java/lhdiff/        tests
data/eclipseTest/            professor's dataset
dataset/                     our dataset
bonus/                       demo repo script and its answers
```

## Credits

- LHDiff: M. Asaduzzaman, C. K. Roy, K. A. Schneider and M. Di Penta, "LHDiff: A Language-Independent
  Hybrid Approach for Tracking Source Code Lines," ICSM 2013. The steps and parameter values come from
  this paper.
- SimHash: M. Charikar, STOC 2002. Edit distance: V. I. Levenshtein, 1966.
- Bug-introducing changes: J. Sliwerski, T. Zimmermann and A. Zeller, "When do changes induce fixes?",
  MSR 2005.
- The professor's dataset comes from S. P. Reiss, "Tracking source locations," ICSE 2008.
- Some dataset files come from Apache Commons CLI and psf/requests (both under the Apache License 2.0).
- We only used the Java standard library, no outside packages.
