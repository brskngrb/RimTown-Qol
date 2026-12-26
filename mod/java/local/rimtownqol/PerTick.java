package local.rimtownqol;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;

/** Answers that other mods work out again for every frame although they can only change once per tick. */
public final class PerTick {
    /** Off makes the other mods do all their work again; only for measuring the difference. */
    public static boolean on = true;

    private static final Class<?>[] TOWING = {
            find("com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity"), find("com.atsuishio.superbwarfare.entity.misc.CatapultShuttleEntity")};
    private static ClientLevel towLevel;
    private static long towTick = Long.MIN_VALUE;
    private static boolean tow = true;

    /** Whether anything SuperbWarfare could draw a towing chain for exists at all. */
    public static boolean mayTow() {
        ClientLevel level = Minecraft.getInstance().level;
        if (!on || level == null || TOWING[0] == null || TOWING[1] == null) return true;
        if (level != towLevel || level.getGameTime() != towTick) {
            towLevel = level;
            towTick = level.getGameTime();
            tow = false;
            for (Entity e : level.entitiesForRendering()) if (TOWING[0].isInstance(e) || TOWING[1].isInstance(e)) { tow = true; break; }
        }
        return tow;
    }

    /** Changes once per tick; never the same for two levels in a row. */
    public static long now() {
        ClientLevel level = Minecraft.getInstance().level;
        return level == null ? Long.MIN_VALUE : level.getGameTime() * 31 + System.identityHashCode(level);
    }

    private static java.lang.reflect.Method empty;

    /** CatPerformanceOutline.Indicators.empty(); false when it cannot be asked. */
    public static boolean noIndicators(Object indicators) {
        try {
            if (empty == null) { empty = indicators.getClass().getDeclaredMethod("empty"); empty.setAccessible(true); }
            return (boolean) empty.invoke(indicators);
        } catch (Throwable t) { return false; }
    }

    private static Class<?> find(String name) {
        try { return Class.forName(name, false, PerTick.class.getClassLoader()); } catch (Throwable t) { return null; }
    }

    private PerTick() {}

    private static Boolean create;

    /** Whether Create is there, which does not change while the game runs. */
    public static boolean create(java.util.function.Supplier<Boolean> ask) {
        Boolean known = create;
        if (known == null) create = known = ask.get();
        return known;
    }
}
