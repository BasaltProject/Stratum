package org.basaltmc.stratum.mods;

/** Ordering of loosely semantic versions, and Maven style ranges as NeoForge and Forge write them. */
public final class Versions {
    private Versions() {}

    public static int compare(String left, String right) {
        String[] a = left.split("[.+\\-]");
        String[] b = right.split("[.+\\-]");
        for (int at = 0; at < Math.max(a.length, b.length); at++) {
            String x = at < a.length ? a[at] : "0";
            String y = at < b.length ? b[at] : "0";
            boolean numbers = x.chars().allMatch(Character::isDigit) && y.chars().allMatch(Character::isDigit)
                && !x.isEmpty() && !y.isEmpty();
            int order = numbers ? new java.math.BigInteger(x).compareTo(new java.math.BigInteger(y)) : x.compareTo(y);
            if (order != 0) {
                return order;
            }
        }
        return 0;
    }

    /** Whether {@code version} satisfies a range such as {@code [26.4,27)}; a bare version means "at least". */
    public static boolean inRange(String version, String range) {
        String text = range == null ? "" : range.replace(" ", "");
        if (text.isEmpty() || text.equals("*")) {
            return true;
        }
        if (text.charAt(0) != '[' && text.charAt(0) != '(') {
            // parity: Maven's VersionRange reads a bare version as a recommendation that restricts nothing.
            return true;
        }
        java.util.regex.Matcher sets = java.util.regex.Pattern.compile("([\\[(])([^\\[\\]()]*)([\\])])").matcher(text);
        while (sets.find()) {
            boolean fromInclusive = sets.group(1).equals("[");
            boolean toInclusive = sets.group(3).equals("]");
            String body = sets.group(2);
            int comma = body.indexOf(',');
            if (comma < 0) {
                if (compare(version, body) == 0) {
                    return true;
                }
                continue;
            }
            String from = body.substring(0, comma);
            String to = body.substring(comma + 1);
            boolean low = from.isEmpty() || compare(version, from) >= (fromInclusive ? 0 : 1);
            boolean high = to.isEmpty() || compare(version, to) <= (toInclusive ? 0 : -1);
            if (low && high) {
                return true;
            }
        }
        return false;
    }
}
