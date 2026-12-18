package lhdiff;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Small self-checking test suite with no external dependencies.
 *
 * <pre>
 *   javac -d out src/main/java/lhdiff/*.java src/main/java/lhdiff/eval/*.java src/test/java/lhdiff/SelfCheck.java
 *   java -cp out lhdiff.SelfCheck
 * </pre>
 */
public class SelfCheck {

    private static int passed = 0;
    private static final List<String> failures = new ArrayList<>();

    public static void main(String[] args) {
        preprocessing();
        similarity();
        simHash();
        unchangedFile();
        deletedLine();
        movedMethod();
        renamedParameters();
        splitLine();
        mergedLines();
        oneBasedOutput();

        System.out.println(passed + " checks passed, " + failures.size() + " failed");
        for (String f : failures) {
            System.out.println("  FAILED: " + f);
        }
        if (!failures.isEmpty()) {
            System.exit(1);
        }
    }

    static void preprocessing() {
        Preprocessor lh = new Preprocessor(Preprocessor.Mode.LHDIFF, false);
        check("punctuation removed, braces kept",
                lh.normalize("  public int add(int a, int b) {"), "public int add int a int b {");
        Preprocessor ops = new Preprocessor(Preprocessor.Mode.KEEP_OPERATORS, true);
        check("operators kept as tokens", ops.normalize("return x-y;"), "return x - y");
        check("operators distinguish lines",
                !ops.normalize("return x - y;").equals(ops.normalize("return x % y;")), true);
        check("trailing comment stripped", ops.normalize("int a = 1; // counter"), "int a = 1");
        check("inline block comment stripped", ops.normalize("f(\"int\"/*nonNLS*/.x())"), "f int x");
        check("comment marker inside string kept",
                Preprocessor.stripTrailingComments("s = \"http://x\";"), "s = \"http://x\";");
        check("comment-only line keeps its text",
                Preprocessor.stripTrailingComments("// adds two numbers"), "// adds two numbers");
    }

    static void similarity() {
        check("levenshtein kitten/sitting", SimilarityUtil.levenshtein("kitten", "sitting"), 3);
        check("levenshtein similarity of equal strings",
                SimilarityUtil.levenshteinSimilarity("abc", "abc"), 1.0);
        Map<String, Integer> a = SimilarityUtil.termFrequencies("a b c");
        Map<String, Integer> b = SimilarityUtil.termFrequencies("a b c");
        check("cosine of equal vectors", Math.round(SimilarityUtil.cosine(a, b) * 1000) / 1000.0, 1.0);
        check("cosine of disjoint vectors",
                SimilarityUtil.cosine(a, SimilarityUtil.termFrequencies("x y")), 0.0);
    }

    static void simHash() {
        long h1 = SimHash.of("public int add int a int b");
        check("simhash is deterministic", SimHash.hammingDistance(h1, SimHash.of("public int add int a int b")), 0);
        long far = SimHash.of("completely different tokens here now");
        long near = SimHash.of("public int add int x int b");
        check("similar strings are closer than different ones",
                SimHash.hammingDistance(h1, near) < SimHash.hammingDistance(h1, far), true);
    }

    static void unchangedFile() {
        String[] f = {"class A {", "  int x;", "}"};
        check("unchanged file maps to itself", LHDiff.mapIndices(f, f), new int[] {0, 1, 2});
    }

    static void deletedLine() {
        String[] a = {"class A {", "  int x;", "  int removedField;", "  int y;", "}"};
        String[] b = {"class A {", "  int x;", "  int y;", "}"};
        check("deleted line maps to -1", LHDiff.mapIndices(a, b), new int[] {0, 1, -1, 2, 3});
    }

    static void movedMethod() {
        String[] a = {
            "class A {",
            "  int first() {", "    return computeFirstValue();", "  }",
            "  int second() {", "    return computeSecondValue();", "  }",
            "}"};
        String[] b = {
            "class A {",
            "  int second() {", "    return computeSecondValue();", "  }",
            "  int first() {", "    return computeFirstValue();", "  }",
            "}"};
        int[] m = LHDiff.mapIndices(a, b);
        check("moved method header found", m[1], 4);
        check("moved method body found", m[2], 5);
        check("method that stayed is found", m[5], 2);
    }

    static void renamedParameters() {
        String[] a = {"class C {", "  int subtract(int a, int b) {", "    return a - b;", "  }", "}"};
        String[] b = {"class C {", "  // subtracts", "  int subtract(int x, int y) {", "    return x - y;", "  }", "}"};
        int[] m = LHDiff.mapIndices(a, b);
        check("renamed signature mapped", m[1], 2);
        check("renamed body mapped", m[2], 3);
    }

    static void splitLine() {
        String[] a = {"void f() {", "  print(\"Add: \" + add(5, 3) + \", Subtract: \" + subtract(5, 3));", "}"};
        String[] b = {"void f() {", "  print(\"Add: \" + add(5, 3));", "  print(\"Subtract: \" + subtract(5, 3));", "}"};
        check("split line maps to first fragment", LHDiff.mapIndices(a, b)[1], 1);
    }

    static void mergedLines() {
        String[] a = {"void put() {", "  System.arraycopy(", "    keyTable,", "    0,", "    newTable,", "    0,",
            "    size);", "  done();", "}"};
        String[] b = {"void put() {", "  System.arraycopy(keyTable, 0, newTable, 0, size);", "  done();", "}"};
        int[] m = LHDiff.mapIndices(a, b);
        check("merged fragments map to the joined line",
                new int[] {m[1], m[2], m[3], m[4], m[5], m[6]}, new int[] {1, 1, 1, 1, 1, 1});
    }

    static void oneBasedOutput() {
        List<LineMapping> out = new LHDiff().map(List.of("a", "b"), List.of("b"));
        check("output is one-based with -1", out.get(0) + " | " + out.get(1), "1 -1 | 2 1");
    }

    // ------------------------------------------------------------------ helpers
    private static void check(String name, Object actual, Object expected) {
        boolean ok = actual instanceof int[] && expected instanceof int[]
                ? java.util.Arrays.equals((int[]) actual, (int[]) expected)
                : actual.equals(expected);
        if (ok) {
            passed++;
        } else {
            String a = actual instanceof int[] ? java.util.Arrays.toString((int[]) actual) : String.valueOf(actual);
            String e = expected instanceof int[] ? java.util.Arrays.toString((int[]) expected) : String.valueOf(expected);
            failures.add(name + " (expected " + e + ", got " + a + ")");
        }
    }
}
