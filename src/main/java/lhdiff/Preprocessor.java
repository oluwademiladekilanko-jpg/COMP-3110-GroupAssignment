package lhdiff;

import java.util.ArrayList;
import java.util.List;

/**
 * Step 1: normalizes lines before they are compared.
 *
 * <p>Following LHDiff, runs of whitespace become one space, leading and trailing whitespace is
 * removed, and parentheses and punctuation are deleted while curly braces are kept, because braces
 * carry block structure.
 *
 * <p>Extension (optional): comments that start and end on a line holding code are removed
 * ({@code //...} and {@code /*...*&#47;}). A line that holds only a comment keeps its comment text,
 * so comment lines can still be told apart from blank lines.
 */
public class Preprocessor {

    /** How much normalization to apply. */
    public enum Mode {
        /** Only trims leading and trailing whitespace (used by the exact-match baseline). */
        TRIM,
        /** LHDiff normalization: collapse whitespace, drop punctuation except braces. */
        LHDIFF,
        /**
         * Extension: like LHDIFF, but operators (+ - * / % = < > ! & | ^ ~ ? :) are kept as
         * separate tokens, so that "return x - y" and "return x % y" stay different.
         */
        KEEP_OPERATORS
    }

    private static final String OPERATORS = "+-*/%=<>!&|^~?:";

    private final Mode mode;
    private final boolean stripComments;

    public Preprocessor(Mode mode, boolean stripComments) {
        this.mode = mode;
        this.stripComments = stripComments;
    }

    public List<String> normalizeAll(List<String> lines) {
        List<String> out = new ArrayList<>(lines.size());
        for (String line : lines) {
            out.add(normalize(line));
        }
        return out;
    }

    public String normalize(String line) {
        if (mode == Mode.TRIM) {
            return line.trim();
        }
        String s = stripComments ? stripTrailingComments(line) : line;
        StringBuilder sb = new StringBuilder(s.length());
        boolean pendingSpace = false;
        boolean lastWasOperator = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            boolean word = Character.isLetterOrDigit(c) || c == '_' || c == '{' || c == '}';
            boolean operator = mode == Mode.KEEP_OPERATORS && OPERATORS.indexOf(c) >= 0;
            if (word || operator) {
                // operators form their own tokens ("==" stays together, "a+b" becomes "a + b")
                boolean boundary = pendingSpace || (operator != lastWasOperator);
                if (boundary && sb.length() > 0) {
                    sb.append(' ');
                }
                sb.append(c);
                pendingSpace = false;
                lastWasOperator = operator;
            } else {
                pendingSpace = true; // whitespace and punctuation both act as separators
            }
        }
        return sb.toString();
    }

    /**
     * Removes comments from a line that also holds code. String and character literals are
     * skipped so that "http://..." is not mistaken for a comment. Comment-only lines are returned
     * unchanged.
     */
    static String stripTrailingComments(String line) {
        StringBuilder code = new StringBuilder(line.length());
        boolean inString = false;
        boolean inChar = false;
        int i = 0;
        while (i < line.length()) {
            char c = line.charAt(i);
            char next = i + 1 < line.length() ? line.charAt(i + 1) : '\0';
            if (inString || inChar) {
                code.append(c);
                if (c == '\\' && next != '\0') {
                    code.append(next);
                    i += 2;
                    continue;
                }
                if (inString && c == '"') {
                    inString = false;
                } else if (inChar && c == '\'') {
                    inChar = false;
                }
                i++;
            } else if (c == '/' && next == '/') {
                break; // rest of the line is a comment
            } else if (c == '/' && next == '*') {
                int end = line.indexOf("*/", i + 2);
                if (end < 0) {
                    break; // comment continues on the next line
                }
                code.append(' ');
                i = end + 2;
            } else {
                if (c == '"') {
                    inString = true;
                } else if (c == '\'') {
                    inChar = true;
                }
                code.append(c);
                i++;
            }
        }
        // A line that was only a comment keeps its text.
        return code.toString().trim().isEmpty() ? line : code.toString();
    }
}
