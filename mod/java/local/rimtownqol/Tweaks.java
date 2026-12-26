package local.rimtownqol;

import java.lang.ref.WeakReference;
import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;

/** Shared by the mixins that save other mods repeated work. -Drimtownqol.tweaks=false turns those off, to compare. */
public final class Tweaks {
    public static boolean ON = !"false".equals(System.getProperty("rimtownqol.tweaks"));

    /** The thread that is reading an equipment slot for which weapons do not matter, or null. Only the render thread writes it, and each thread only looks for itself, so it need not be volatile. */
    public static Thread noWeapons;

    /** Remembers for the rest of the tick that an entity does not have something. Client entities only. */
    public static final class Without {
        private WeakReference<LivingEntity> entity = new WeakReference<>(null);
        private long tick;
        private boolean without;

        public boolean test(LivingEntity who, Predicate<LivingEntity> has) {
            if (!ON || who == null || !who.level().isClientSide) return false;
            long now = who.level().getGameTime();
            if (entity.get() != who || tick != now) {
                without = !has.test(who);
                if (entity.get() != who) entity = new WeakReference<>(who);
                tick = now;
            }
            return without;
        }
    }

    private Tweaks() {}
}
