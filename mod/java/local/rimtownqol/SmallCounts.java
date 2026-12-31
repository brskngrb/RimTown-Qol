package local.rimtownqol;

/** Counts below ten thousand as Sophisticated Core writes them, without a formatter. */
public final class SmallCounts {
    /** Null when it takes more than that. */
    public static String text(int count, int maxCharacters) {
        if (count < 0 || count >= 10_000 || maxCharacters < 4) return null;
        if (count < 1000) return Integer.toString(count);
        int rest = count % 1000;
        return count / 1000 + (rest < 10 ? ",00" : rest < 100 ? ",0" : ",") + rest;
    }

    private SmallCounts() {}
}
