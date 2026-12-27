package local.tickguard;

import net.neoforged.neoforge.common.ModConfigSpec;

final class Config {
    static final ModConfigSpec SPEC;
    static final ModConfigSpec.BooleanValue ENABLED, TELL_OPS;
    static final ModConfigSpec.IntValue FREEZE_AFTER, GIVE_UP_AFTER;
    static {
        var b = new ModConfigSpec.Builder();
        ENABLED = b.comment("Off: errors stop the server, as without this mod.").define("enabled", true);
        FREEZE_AFTER = b.comment("An entity or block entity that fails this often within a minute is paused until the next restart or /tickguard retry.", "A player is disconnected instead.").defineInRange("freezeAfter", 3, 1, 1000);
        GIVE_UP_AFTER = b.comment("If a whole world, or the whole server tick, fails this many ticks in a row, let the server stop with a normal crash report.", "20 ticks are one second. 0 = never stop.").defineInRange("giveUpAfterTicks", 200, 0, 1_000_000);
        TELL_OPS = b.comment("Tell operators in chat about new problems.").define("tellOperators", true);
        SPEC = b.build();
    }
    private Config() {}
}
