# COMP-3110 Project: Tracking Lines Across File Versions

A Java tool that tells you, for every line of an old version of a file, which line it became in the
new version (or `-1` if it was deleted). It re-implements the LHDiff technique (Asaduzzaman et al.,
ICSM 2013) and adds four extensions of our own. It also includes an SZZ-style bonus tool that finds
the commits that introduced bugs.

| | Provided dataset (298 mappings) | Our dataset (137 mappings) |
|---|---|---|
| Exact-match baseline | 31.88% | 57.66% |
| LHDiff as published | 77.52% | 76.64% |
| **Our tool (full)** | **87.92%** | **91.24%** |

## Requirements

- Java 17 or newer (`java -version`)
- Maven (optional; plain `javac` also works)
- git (only for the bonus tool)

## Build

With Maven:

```bash
mvn package            # creates target/lhdiff-1.0.jar
```

Without Maven (macOS / Linux / Git Bash):

```bash
mkdir -p out
javac -d out $(find src/main/java -name "*.java")
```

Without Maven (Windows PowerShell):

```powershell
mkdir out
javac -d out (Get-ChildItem -Recurse src\main\java -Filter *.java).FullName
```

The examples below use `-cp out`; with Maven, use `-cp target/classes` or `java -jar target/lhdiff-1.0.jar`.

## Track lines between two files (Task 1)

```bash
java -cp out lhdiff.Main dataset/Calculator_1.java dataset/Calculator_2.java
```

Output: one line per line of the old file, `oldLine newLine`, one-based, `-1` = no counterpart:

```
Old New
1 1
2 2
3 4
4 5
...
26 -1
```

Add `--config NAME` to run another configuration (see below).

## Evaluate (Task 3)

```bash
java -cp out lhdiff.eval.Evaluator data/eclipseTest dataset          # full tool
java -cp out lhdiff.eval.Evaluator -v data/eclipseTest dataset       # also list every wrong mapping
java -cp out lhdiff.eval.Evaluator --compare data/eclipseTest dataset  # every configuration
```

The evaluator prints total, correct, incorrect and accuracy per dataset plus the combined result,
and splits errors into Reiss's categories: *change* (wrong line), *spurious* (mapped although
deleted) and *eliminate* (reported deleted although it still exists).

| Configuration | What runs |
|---|---|
| `baseline` | exact matching of trimmed lines with LCS (our first version) |
| `diff` | LHDiff normalization + LCS (Steps 1-2) |
| `lhdiff` | Steps 1-5 as published |
| `full` (default) | Steps 1-5 + our extensions |
| `no-comments`, `no-operators`, `no-global`, `no-refine`, `no-merge` | full minus one extension |

## How it works

1. **Preprocess** each line: collapse whitespace, remove punctuation except braces (LHDiff).
   *Extensions:* keep operators as tokens, and remove comments from lines that also hold code.
2. **Anchor unchanged lines** with a longest common subsequence (LCS), like Unix diff.
3. **Candidates:** for each unmatched old line, the 15 unmatched new lines with the most similar
   64-bit SimHash fingerprints of content and context (4 non-blank lines above and below).
4. **Resolve:** score = 0.6 x Levenshtein similarity of the lines + 0.4 x cosine similarity of
   their contexts; accept if >= 0.45. *Extension:* assign all pairs globally by score, one-to-one.
5. **Line splits:** join up to 8 new lines; map to the first fragment if similarity >= 0.85.
   *Extensions:* move a Step-4 match to the first fragment of a split, and detect lines **merged**
   into one.

| Class | Responsibility |
|---|---|
| `Preprocessor` | Step 1 |
| `DiffDetector` | Step 2 |
| `SimHash`, `SimilarityUtil`, `SourceFile` | fingerprints, Levenshtein, cosine, per-line context |
| `CandidateGenerator` | Step 3 |
| `ConflictResolver` | Step 4 |
| `LineSplitDetector`, `LineMergeDetector` | Step 5 and the merge extension |
| `LHDiff`, `Options`, `Main` | pipeline, configurations, command line |
| `eval.GroundTruthParser`, `eval.Evaluator` | read XML ground truth, compute accuracy |
| `szz.GitRepo`, `szz.BugIntroducingFinder`, `szz.SzzEvaluation` | bonus task |

## Tests

```bash
javac -d out $(find src -name "*.java")
java -cp out lhdiff.SelfCheck
```

## Dataset (Task 2)

`dataset/` holds our five file pairs and their XML ground truth (137 mappings). See
[dataset/README.md](dataset/README.md) for sources, change types and how mappings were decided.
The instructor's dataset is in `data/eclipseTest/`.

## Bonus: bug-introducing changes

```bash
bash bonus/create_history.sh /tmp/szz-demo          # builds a git history with 8 known bugs
java -cp out lhdiff.szz.BugIntroducingFinder /tmp/szz-demo
java -cp out lhdiff.szz.SzzEvaluation /tmp/szz-demo bonus/ground_truth.tsv
```

The finder takes fix commits (subject contains fix, bug, defect, patch or `#number`), finds the
lines each fix changed, and follows each line back through history with our tracker until its
text last changed. Because the tracker ignores whitespace, comments and moves, it gets past
commits that only reformat or move the buggy line, where `git blame` stops.
On Windows, run the script from Git Bash.

## Repository layout

```
src/main/java/lhdiff/        line tracker
src/main/java/lhdiff/eval/   evaluation
src/main/java/lhdiff/szz/    bonus tool
src/test/java/lhdiff/        self-check tests
data/eclipseTest/            instructor's dataset
dataset/                     our new dataset
bonus/                       demo history script and its ground truth
```

## Acknowledgements

- Algorithm and parameter values: M. Asaduzzaman, C. K. Roy, K. A. Schneider and M. Di Penta,
  "LHDiff: A Language-Independent Hybrid Approach for Tracking Source Code Lines," ICSM 2013.
- SimHash: M. Charikar, STOC 2002. Edit distance: V. I. Levenshtein, 1966.
- Bug-introducing changes: J. Sliwerski, T. Zimmermann and A. Zeller, "When do changes induce fixes?", MSR 2005.
- Provided benchmark: S. P. Reiss, "Tracking source locations," ICSE 2008.
- Dataset files from Apache Commons CLI and psf/requests (Apache License 2.0).
- No third-party libraries are used; only the Java standard library.
