package local.rimtownqol.hemo;

import breenihilation.hemodynamics.client.body.BloodBodyDraw;
import breenihilation.hemodynamics.client.body.BloodBodyStainClient;
import com.mojang.blaze3d.vertex.PoseStack;
import local.rimtownqol.Feature;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.RenderArmEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Opens a Hemodynamics "bloody draw" around every player drawn by YSM. YSM itself is only read, never patched.
 * This package and hemomixin are hemoysm 0.1.0 (MIT, see LICENSE-hemoysm.txt), made part of this mod.
 */
public final class HemoYsm {
    public static final Logger LOG = LoggerFactory.getLogger("RimTownQoL blood");
    private static final String YSM_PACKAGE = "com.elfmcys.yesstevemodel.";
    private static boolean broken;

    /** What is being drawn right now. Render thread only. */
    public static final class Drawing {
        public final AbstractClientPlayer player;
        public final String texture;
        final PoseStack poses;
        /** null for the whole body, otherwise the one first-person arm. */
        final HumanoidArm arm;
        final Object owner;

        Drawing(AbstractClientPlayer player, String texture, PoseStack poses, HumanoidArm arm, Object owner) {
            this.player = player;
            this.texture = texture;
            this.poses = poses;
            this.arm = arm;
            this.owner = owner;
        }

        /** What is really on the model: some models show the player's own skin in place of their texture. */
        public String worn() {
            return YsmBridge.worn(player, texture);
        }

        /** The matrix YSM is about to draw with; valid when YSM asks for its vertex buffer. */
        public Matrix4f frame() {
            Matrix4f frame = new Matrix4f(poses.last().pose());
            if (arm != null) {
                // YSM applies these after fetching the buffer.
                frame.translate(arm == HumanoidArm.LEFT ? 0.25f : -0.25f, 1.8f, 0f).scale(-1f, -1f, 1f);
            }
            return frame;
        }
    }

    private static Drawing drawing;
    private static boolean painting;

    private HemoYsm() {}

    public static void start() {
        try {
            YsmBridge.init();
        } catch (Throwable t) {
            fail("this YSM version is not supported", t);
            return;
        }
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(EventPriority.LOWEST, false, RenderLivingEvent.Pre.class, e -> beforeBody(e));
        bus.addListener(EventPriority.HIGHEST, true, RenderLivingEvent.Post.class, e -> afterBody(e));
        bus.addListener(EventPriority.HIGHEST, false, RenderArmEvent.class, HemoYsm::beforeArm);
        bus.addListener(EventPriority.LOWEST, true, RenderArmEvent.class, HemoYsm::afterArm);
        LOG.info("Hemodynamics x YSM ready");
    }

    public static Drawing drawing() {
        return drawing;
    }

    /** Whether blood is being painted for a YSM model right now. */
    public static boolean painting() {
        return painting;
    }

    public static void fail(String what, Throwable t) {
        if (!broken) LOG.error("Hemodynamics x YSM switched itself off: {}", what, t);
        broken = true;
    }

    private static boolean isYsm(Object renderer) {
        return renderer.getClass().getName().startsWith(YSM_PACKAGE);
    }

    private static void beforeBody(RenderLivingEvent.Pre<?, ?> event) {
        if (isYsm(event.getRenderer()) && event.getEntity() instanceof AbstractClientPlayer player) {
            begin(player, event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), null);
        }
    }

    private static void afterBody(RenderLivingEvent.Post<?, ?> event) {
        if (drawing != null && drawing.arm == null && drawing.player == event.getEntity() && isYsm(event.getRenderer())) {
            end(event.getPartialTick());
        }
    }

    private static void beforeArm(RenderArmEvent event) {
        begin(event.getPlayer(), event.getPoseStack(), event.getMultiBufferSource(), event.getPackedLight(), event.getArm());
    }

    private static void afterArm(RenderArmEvent event) {
        if (drawing != null && drawing.arm != null) end(1f);
    }

    private static PlayerRenderer vanilla(AbstractClientPlayer player) {
        return Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(player) instanceof PlayerRenderer r ? r : null;
    }

    private static void begin(AbstractClientPlayer player, PoseStack poses, MultiBufferSource source, int light, HumanoidArm arm) {
        if (broken || !Feature.YSM_BLOOD.on()) return;
        abandon();
        if (!BloodBodyStainClient.bloody(player)) return;
        try {
            PlayerRenderer renderer = vanilla(player);
            Object owner = YsmBridge.model(player);
            if (renderer == null || owner == null) return;
            ResourceLocation texture = YsmBridge.texture(owner);
            if (texture == null) return;
            PlayerModel<AbstractClientPlayer> model = renderer.getModel();
            // Hemodynamics skips invisible parts, and vanilla never set this model up.
            model.setAllVisible(true);
            BloodBodyDraw.beginOn(player, model, texture, light, source);
            drawing = new Drawing(player, texture.toString(), poses, arm, owner);
        } catch (Throwable t) {
            fail("could not start a draw", t);
        }
    }

    private static void end(float partialTick) {
        AbstractClientPlayer player = drawing.player;
        abandon();
        try {
            // Places new wounds on the vanilla rest pose and paints them, without drawing the vanilla body.
            PlayerRenderer renderer = vanilla(player);
            painting = true;
            if (renderer != null) BloodBodyStainClient.prepareUnposed(player, renderer, partialTick);
        } catch (Throwable t) {
            fail("could not paint wounds", t);
        } finally {
            painting = false;
        }
    }

    /** Also cleans up after a draw YSM never finished. */
    private static void abandon() {
        if (drawing == null) return;
        BloodBodyDraw.end(drawing.player);
        drawing = null;
    }
}
