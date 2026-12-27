package local.rimtownqol;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import local.rimtownqol.ysm.YsmLooks;
import local.rimtownqol.ysmmixin.OnlyKnownVersion;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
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
    private static Method disguise, proxy, mirror, limbs, missing;
    private static final boolean YSM = OnlyKnownVersion.known();
    private static boolean broken, listening;
    private static MultiBufferSource.BufferSource own;

    public static Entity shown(Entity bottled) {
        if (broken || !(bottled instanceof LivingEntity mob) || !(mob.level() instanceof ClientLevel level)) return bottled;
        try {
            if (mirror == null) find();
            Object look = disguise.invoke(null, mob);
            if (look == null || !(proxy.invoke(null, level, look) instanceof LivingEntity stand)) return bottled;
            dress(mob, stand, look);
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

    /** Draws what is in the bottle; a stand-in at once, through buffers of its own, so that it is there before any glass. */
    public static void draw(Entity body, MultiBufferSource buffers, Consumer<MultiBufferSource> draw) {
        if (!SHOWN.contains(body)) { draw.accept(buffers); return; }
        if (body instanceof Player player && YSM) YsmLooks.dress(player, () -> lost(player));
        if (own == null) own = MultiBufferSource.immediate(new ByteBufferBuilder(1 << 16));
        try { draw.accept(own); } finally { own.endBatch(); }
    }

    private static int lost(LivingEntity stand) {
        try { return (int) missing.invoke(limbs.invoke(null, stand)); }
        catch (ReflectiveOperationException e) { return 0; }
    }

    /** Players always carry their name above them, other mobs in bottles do not. */
    private static void nameTag(RenderNameTagEvent event) {
        if (SHOWN.contains(event.getEntity())) event.setCanRender(TriState.FALSE);
    }

    private static void find() throws ReflectiveOperationException {
        Class<?> plate = Class.forName("com.chromeware.faceplate.Faceplate"), look = Class.forName("com.chromeware.faceplate.Disguise"),
            client = Class.forName("com.chromeware.client.faceplate.FaceplateClient");
        limbs = Class.forName("com.chromeware.body.LimbAttachments").getMethod("get", LivingEntity.class);
        missing = Class.forName("com.chromeware.body.LimbState").getMethod("missingMask");
        disguise = plate.getMethod("disguise", Entity.class);
        proxy = client.getDeclaredMethod("proxy", ClientLevel.class, look);
        proxy.setAccessible(true);
        Method m = findMirror(client, look);
        m.setAccessible(true);
        mirror = m;
    }

    /** Chromeware 1.5.5 also wants to be told the look, 1.5.1 and before do not. */
    private static Method findMirror(Class<?> client, Class<?> look) throws NoSuchMethodException {
        try { return client.getDeclaredMethod("mirror", LivingEntity.class, LivingEntity.class, look); }
        catch (NoSuchMethodException older) { return client.getDeclaredMethod("mirror", LivingEntity.class, LivingEntity.class); }
    }

    private static void dress(LivingEntity mob, LivingEntity stand, Object look) throws ReflectiveOperationException {
        if (mirror.getParameterCount() == 3) mirror.invoke(null, mob, stand, look);
        else mirror.invoke(null, mob, stand);
    }

    private BottledMimics() {}
}
