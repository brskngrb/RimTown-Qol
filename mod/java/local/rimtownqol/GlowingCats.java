package local.rimtownqol;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;

/** The entities the cat mod has ever kept a glow for. No other can glow, so only these need to be looked at. */
public final class GlowingCats {
    private static final Set<Integer> IDS = ConcurrentHashMap.newKeySet();

    public static void mark(Entity entity) {
        if (entity != null && entity.level().isClientSide) IDS.add(entity.getId());
    }

    /** Null as long as nothing was marked, which may also mean that marking does not work with this version of the cat mod. */
    public static List<Entity> in(ClientLevel level) {
        if (!PerTick.on || IDS.isEmpty()) return null;
        List<Entity> there = new ArrayList<>();
        for (int id : IDS) {
            Entity entity = level.getEntity(id);
            if (entity != null) there.add(entity);
        }
        return there;
    }

    private GlowingCats() {}
}
