package local.rimtownqol;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;

/** Remembers until the next tick that somebody does not wear a curio. One that is worn is always looked up again, so its state is never old. */
public final class NoCurio {
    private static final Map<LivingEntity, Set<Item>> NONE = new IdentityHashMap<>();
    private static long when = Long.MIN_VALUE;

    public static <T> Optional<T> find(LivingEntity wearer, Item item, Supplier<Optional<T>> search) {
        if (!PerTick.on || wearer == null || !RenderSystem.isOnRenderThread() || !wearer.level().isClientSide) return search.get();
        long now = PerTick.now();
        if (now != when) { NONE.clear(); when = now; }
        Set<Item> none = NONE.get(wearer);
        if (none != null && none.contains(item)) return Optional.empty();
        Optional<T> found = search.get();
        if (found.isEmpty()) NONE.computeIfAbsent(wearer, w -> new HashSet<>()).add(item);
        return found;
    }

    private NoCurio() {}
}
