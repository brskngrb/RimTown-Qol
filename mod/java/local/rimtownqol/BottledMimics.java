package local.rimtownqol;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import org.slf4j.LoggerFactory;

/**
 * A Chromeware mob that passes for a player or another mob is sent to everyone as that, so only the server knows what it is. Mob Bottle keeps
 * the real one, and would show that. Its look, its gear and the limbs it has lost are all in the bottle too: Chromeware's own stand-in wears them.
 */
public final class BottledMimics {
    private static final Set<Entity> SHOWN = Collections.newSetFromMap(new WeakHashMap<>());
    private static Method disguise, proxy, mirror;
    private static boolean broken, listening;

    public static Entity shown(Entity bottled) {
        if (broken || !(bottled instanceof LivingEntity mob) || !(mob.level() instanceof ClientLevel level)) return bottled;
        try {
            if (mirror == null) find();
            Object look = disguise.invoke(null, mob);
            if (look == null || !(proxy.invoke(null, level, look) instanceof LivingEntity stand)) return bottled;
            mirror.invoke(null, mob, stand);
            stand.hurtTime = 0; // It would never fade in there.
            SHOWN.add(stand);
            if (!listening) {
                listening = true;
                NeoForge.EVENT_BUS.addListener(BottledMimics::nameTag);
            }
            return stand;
        } catch (ReflectiveOperationException e) {
            broken = true;
            LoggerFactory.getLogger("RimTownQoL").warn("Could not dress a bottled mob, Chromeware may have changed", e);
            return bottled;
        }
    }

    /** Players always carry their name above them, other mobs in bottles do not. */
    private static void nameTag(RenderNameTagEvent event) {
        if (SHOWN.contains(event.getEntity())) event.setCanRender(TriState.FALSE);
    }

    private static void find() throws ReflectiveOperationException {
        Class<?> plate = Class.forName("com.chromeware.faceplate.Faceplate"), look = Class.forName("com.chromeware.faceplate.Disguise"),
            client = Class.forName("com.chromeware.client.faceplate.FaceplateClient");
        disguise = plate.getMethod("disguise", Entity.class);
        proxy = client.getDeclaredMethod("proxy", ClientLevel.class, look);
        proxy.setAccessible(true);
        Method m = client.getDeclaredMethod("mirror", LivingEntity.class, LivingEntity.class);
        m.setAccessible(true);
        mirror = m;
    }

    private BottledMimics() {}
}
