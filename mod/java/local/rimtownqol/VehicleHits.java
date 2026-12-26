package local.rimtownqol;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** The search SuperbWarfare makes for its own vehicles, after every search for what somebody looks at. */
public final class VehicleHits {
    private static final Present VEHICLES = new Present("com.atsuishio.superbwarfare.entity.OBBEntity");

    /** It only uses the vehicles among what is found, so without any vehicle there is nothing to search for. */
    public static List<Entity> search(Level level, Entity from, AABB box, Predicate<? super Entity> filter) {
        return PerTick.on && level.isClientSide && !VEHICLES.any() ? List.of() : level.getEntities(from, box, filter);
    }

    private VehicleHits() {}
}
