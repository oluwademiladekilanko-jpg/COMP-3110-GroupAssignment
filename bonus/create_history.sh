#!/usr/bin/env bash
# Builds a small git repository whose bug-introducing commits are known, for evaluating
# lhdiff.szz.BugIntroducingFinder. Usage: bash bonus/create_history.sh <targetDir>
# Each scenario S1..S8 lives in its own file. bonus/ground_truth.tsv lists, for every fix commit,
# the commit(s) that really introduced the bug.
set -euo pipefail

target="${1:?usage: create_history.sh <targetDir>}"
rm -rf "$target"
mkdir -p "$target/src"
cd "$target"
git init -q
git config user.name "Demo Author"
git config user.email "demo@example.com"
git config commit.gpgsign false

n=0
commit() {
  n=$((n + 1))
  local date="2024-01-01T10:$(printf '%02d' "$n"):00+0000"
  git add -A
  GIT_AUTHOR_DATE="$date" GIT_COMMITTER_DATE="$date" git commit -q -m "$1"
}

# ---------------------------------------------------------------- S1: buggy method moved
cat > src/Calculator.java <<'EOF'
public class Calculator {
    public int multiply(int a, int b) {
        int result = 0;
        for (int i = 0; i < b; i++) {
            result += a;
        }
        return result;
    }
}
EOF
commit "S1: add Calculator with multiply"

cat > src/Calculator.java <<'EOF'
public class Calculator {
    public double divide(int a, int b) {
        return a / b;
    }

    public int multiply(int a, int b) {
        int result = 0;
        for (int i = 0; i < b; i++) {
            result += a;
        }
        return result;
    }
}
EOF
commit "S1: add divide"

cat > src/Calculator.java <<'EOF'
public class Calculator {
    public int multiply(int a, int b) {
        int result = 0;
        for (int i = 0; i < b; i++) {
            result += a;
        }
        return result;
    }

    public double divide(int a, int b) {
        return a / b;
    }
}
EOF
commit "S1: move divide below multiply"

sed -i.bak 's|return a / b;|return (double) a / b;|' src/Calculator.java && rm src/Calculator.java.bak
commit "S1: fix #1 integer division in divide"

# ---------------------------------------------------------------- S2: direct fix
cat > src/Stats.java <<'EOF'
public class Stats {
    public static double average(int[] values) {
        int sum = 0;
        for (int v : values) {
            sum += v;
        }
        return sum / values.length;
    }
}
EOF
commit "S2: add Stats.average"

sed -i.bak 's|return sum / values.length;|return values.length == 0 ? 0 : (double) sum / values.length;|' src/Stats.java && rm src/Stats.java.bak
commit "S2: fix #2 average of empty array"

# ---------------------------------------------------------------- S3: buggy line re-indented
cat > src/Parser.java <<'EOF'
public class Parser {
    public int parse(String text) {
        int value = Integer.parseInt(text);
        return value;
    }
}
EOF
commit "S3: add Parser.parse"

cat > src/Parser.java <<'EOF'
public class Parser {
    public int parse(String text) {
        try {
            int value = Integer.parseInt(text);
            return value;
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
EOF
commit "S3: handle invalid numbers with try/catch"

sed -i.bak 's|Integer.parseInt(text);|Integer.parseInt(text.trim());|' src/Parser.java && rm src/Parser.java.bak
commit "S3: fix #3 trim input before parsing"

# ---------------------------------------------------------------- S4: comment added to buggy line
cat > src/Limits.java <<'EOF'
public class Limits {
    static final int MAX_REQUESTS = 100;

    public boolean reject(int count) {
        if (count > MAX_REQUESTS) {
            return true;
        }
        return false;
    }
}
EOF
commit "S4: add request limit check"

sed -i.bak 's|if (count > MAX_REQUESTS) {|if (count > MAX_REQUESTS) { // reject when over the limit|' src/Limits.java && rm src/Limits.java.bak
commit "S4: document the limit check"

sed -i.bak 's|if (count > MAX_REQUESTS)|if (count >= MAX_REQUESTS)|' src/Limits.java && rm src/Limits.java.bak
commit "S4: fix #4 off-by-one in limit check"

# ---------------------------------------------------------------- S5: buggy line edited by a rename
cat > src/Order.java <<'EOF'
public class Order {
    double price;
    int qty;
    double discount;

    public double total() {
        return price * qty;
    }
}
EOF
commit "S5: add Order.total"

sed -i.bak 's|qty|quantity|g' src/Order.java && rm src/Order.java.bak
commit "S5: rename qty to quantity"

sed -i.bak 's|return price \* quantity;|return price * quantity * (1 - discount);|' src/Order.java && rm src/Order.java.bak
commit "S5: fix #5 apply discount in total"

# ---------------------------------------------------------------- S6: fix only adds lines
cat > src/Greeter.java <<'EOF'
public class Greeter {
    public String displayName(User user) {
        return user.getName().toUpperCase();
    }
}
EOF
commit "S6: add Greeter.displayName"

cat > src/Greeter.java <<'EOF'
public class Greeter {
    public String displayName(User user) {
        if (user == null) {
            return "";
        }
        return user.getName().toUpperCase();
    }
}
EOF
commit "S6: fix #6 null user in displayName"

# ---------------------------------------------------------------- S7: two bugs from two commits
cat > src/Range.java <<'EOF'
public class Range {
    int low;
    int high;

    public boolean contains(int x) {
        if (x < low) return false;
        return true;
    }
}
EOF
commit "S7: add Range.contains with lower bound"

cat > src/Range.java <<'EOF'
public class Range {
    int low;
    int high;

    public boolean contains(int x) {
        if (x < low) return false;
        if (x > high) return false;
        return true;
    }
}
EOF
commit "S7: add upper bound to contains"

sed -i.bak -e 's|if (x < low)|if (x <= low)|' -e 's|if (x > high)|if (x >= high)|' src/Range.java && rm src/Range.java.bak
commit "S7: fix #7 make bounds exclusive"

# ---------------------------------------------------------------- S8: buggy line extracted into a helper
cat > src/Report.java <<'EOF'
public class Report {
    String title;
    int count;
    java.util.List<String> items;

    public String render() {
        StringBuilder sb = new StringBuilder();
        String header = title.toUpperCase() + " (" + count + " items)";
        sb.append(header).append('\n');
        for (String item : items) {
            sb.append(" - ").append(item).append('\n');
        }
        return sb.toString();
    }
}
EOF
commit "S8: add Report.render"

cat > src/Report.java <<'EOF'
public class Report {
    String title;
    int count;
    java.util.List<String> items;

    public String render() {
        StringBuilder sb = new StringBuilder();
        sb.append(header()).append('\n');
        for (String item : items) {
            sb.append(" - ").append(item).append('\n');
        }
        return sb.toString();
    }

    private String header() {
            String header = title.toUpperCase() + " (" + count + " items)";
            return header;
    }
}
EOF
commit "S8: extract header into its own method"

sed -i.bak 's|" (" + count + " items)"|" (" + items.size() + " items)"|' src/Report.java && rm src/Report.java.bak
commit "S8: fix #8 header shows stale item count"

echo "Created $(git rev-list --count HEAD) commits in $target"
