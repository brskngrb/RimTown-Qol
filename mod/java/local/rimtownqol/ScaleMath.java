package local.rimtownqol;

/** Chooses a GUI scale at which a screen needing (needW x needH) GUI pixels fits the window. */
public final class ScaleMath {
    public static final double STEP = 0.5;

    /** Largest half-step scale that fits, never below 1. */
    public static double largest(int windowW, int windowH, int needW, int needH) {
        double fit = Math.min((double) windowW / needW, (double) windowH / needH);
        return Math.max(1, Math.floor(fit / STEP) * STEP);
    }

    /** chosen = 0 means automatic: the preferred scale, or the largest that fits; without a preference, whole scales only. */
    public static double pick(double chosen, double preferred, double largest) {
        if (chosen > 0) return Math.clamp(chosen, 1, largest);
        double automatic = preferred > 0 ? Math.min(preferred, largest) : Math.floor(largest);
        return Math.max(1, automatic);
    }

    private ScaleMath() {}
}
