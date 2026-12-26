package local.rimtownqol.polymorph;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pockyl.diegesis.api.client.DiegesisClient;
import com.pockyl.diegesis.api.client.NodeView;
import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector2f;
import org.joml.Vector3fc;

/** Polymorph's button at one station, and the tray of outputs it slides out. */
public final class Tray {
    public record Option(ResourceLocation recipe, ItemStack output) {}

    /** What Hands-On Vanilla's own choice does once a recipe is picked: tells Polymorph, and the furnace remembers it. */
    public interface Chooser { void choose(StationView view, StationBehavior station, ResourceLocation recipe); }

    private static final ResourceLocation MARKS = ResourceLocation.fromNamespaceAndPath("rimtownqol", "textures/entity/marks.png");
    private static final int SWAP = 0, FRAME = 1, CHOSEN = 2, NONE = -2, BUTTON = -1;
    private static final long SLIDE_MS = 160;
    /** Only one station is worked at at a time. */
    private static Tray active;

    private final Chooser chooser;
    private StationView view;
    private Station station;
    private StationBehavior behavior;
    private NodeView host;
    private boolean resultOff;
    private List<Option> options = List.of();
    private int current = NONE;
    private Layout layout;
    private boolean open;
    private long turned;

    public Tray(Chooser chooser) { this.chooser = chooser; }

    public static Tray active() { return active; }

    public void ready(StationView view, StationBehavior behavior) {
        this.behavior = behavior;
        this.station = Station.of(view.type().id());
        this.host = station == null ? null : view.node("choice_0").orElse(null);
        if (host == null) return;
        this.view = view;
        host.setEnabled(false);
        host.setPainter(this::paint);
        host.setVisible(!options.isEmpty());
    }

    public boolean usable() { return host != null && behavior != null; }

    /** Takes the outputs to choose from; gives the points the recipe viewers must stay clear of, or null when there is nothing to choose. */
    public List<float[]> show(List<Option> matches, ItemStack making) {
        List<Option> now = new ArrayList<>();
        for (Option o : matches)
            if (!o.output().isEmpty() && now.stream().noneMatch(n -> ItemStack.matches(n.output(), o.output()))) now.add(o);
        if (now.size() < 2) { clear(); return null; }
        current = NONE;
        for (int i = 0; i < now.size(); i++) if (ItemStack.matches(now.get(i).output(), making)) current = i;
        if (!same(now, options)) { open = false; turned = 0; }
        options = now;
        layout = station.layout(now.size());
        host.setVisible(true);
        active = this;
        float[] b = layout.board();
        return List.of(xyz(b[0], b[1], station.boardW), xyz(b[2], b[1], station.boardW), xyz(b[0], b[3], station.boardW), xyz(b[2], b[3], station.boardW));
    }

    public void clear() {
        if (active == this) active = null;
        options = List.of();
        open = false;
        turned = 0;
        if (host != null) { host.setVisible(false); quiet(false); }
    }

    /** The result floats above the button on the screen; while the mouse is on ours, it must not answer too. */
    private void quiet(boolean on) {
        if (on == resultOff) return;
        resultOff = on;
        view.node("result").ifPresent(node -> node.setEnabled(!on));
    }

    private static boolean same(List<Option> a, List<Option> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) if (!a.get(i).recipe().equals(b.get(i).recipe())) return false;
        return true;
    }

    private float[] xyz(float u, float v, float w) { var p = station.point(u, v, w); return new float[]{p.x, p.y, p.z}; }

    private boolean onScreen() { return view.isFocused() && DiegesisClient.isStationScreen(Minecraft.getInstance().screen); }

    // ---- the mouse

    private float[] seen(float u, float v, float w) {
        var p = station.point(u, v, w);
        Vector2f s = DiegesisClient.toScreen(view.toWorld(p.x, p.y, p.z)).orElse(null);
        return s == null ? null : new float[]{s.x, s.y};
    }

    private boolean over(double x, double y, float u, float v, float w, float size) {
        float h = size / 2;
        float[][] c = {seen(u - h, v - h, w), seen(u + h, v - h, w), seen(u + h, v + h, w), seen(u - h, v + h, w)};
        for (float[] p : c) if (p == null) return false;
        return Layout.inside(x, y, c);
    }

    private int under(double x, double y) {
        if (options.isEmpty() || !onScreen()) return NONE;
        if (over(x, y, layout.buttonU(), layout.buttonV(), station.buttonW, Layout.BUTTON)) return BUTTON;
        if (open && slid() > 0.6F)
            for (int i = 0; i < options.size(); i++) {
                float[] t = layout.tile(i);
                if (over(x, y, t[0], t[1], station.boardW + 0.6F, Layout.PITCH)) return i;
            }
        return NONE;
    }

    /** True when the click was the button's or the tray's. */
    public boolean clicked(double x, double y, int button) {
        int at = under(x, y);
        if (at == NONE) { if (open) turn(false); return false; }
        if (button != 0) return true;
        if (at == BUTTON) turn(!open);
        else {
            if (at != current) chooser.choose(view, behavior, options.get(at).recipe());
            turn(false);
        }
        return true;
    }

    private void turn(boolean to) {
        open = to;
        turned = Util.getMillis();
        view.playSound(station.flat ? SoundEvents.ITEM_FRAME_ROTATE_ITEM : SoundEvents.STONE_BUTTON_CLICK_ON, "choice_0", 0.25F, to ? 1.1F : 0.9F);
    }

    public void tooltip(GuiGraphics graphics, int x, int y) {
        int at = under(x, y);
        Minecraft mc = Minecraft.getInstance();
        if (at == NONE || mc.player == null || !mc.player.containerMenu.getCarried().isEmpty()) return;
        if (at == BUTTON) graphics.renderTooltip(mc.font, Component.translatable("rimtownqol.polymorph.button", options.size()), x, y);
        else graphics.renderTooltip(mc.font, options.get(at).output(), x, y);
    }

    // ---- the drawing

    private float slid() {
        float t = Math.min(1, (Util.getMillis() - turned) / (float) SLIDE_MS);
        t = 1 - (1 - t) * (1 - t);
        return open ? t : 1 - t;
    }

    private void paint(PoseStack pose, MultiBufferSource buffers, int light) {
        if (options.isEmpty() || !view.isFocused()) return;
        Minecraft mc = Minecraft.getInstance();
        var window = mc.getWindow();
        int at = under(mc.mouseHandler.xpos() * window.getGuiScaledWidth() / window.getScreenWidth(), mc.mouseHandler.ypos() * window.getGuiScaledHeight() / window.getScreenHeight());
        quiet(at != NONE);
        Vector3fc from = host.definition().transform().pos();
        pose.pushPose();
        pose.translate(-from.x(), -from.y(), -from.z());
        pose.mulPose(station.turn());
        mark(pose, buffers, SWAP, layout.buttonU(), layout.buttonV(), station.buttonW, Layout.BUTTON * (at == BUTTON ? 1.1F : 1), open ? station.chosen : station.ink, at == BUTTON ? LightTexture.FULL_BRIGHT : light);
        float out = slid();
        if (out > 0.02F) {
            // The board slides out from the block's edge.
            pose.pushPose();
            pose.translate(station.edgeU, station.middleV, 0);
            pose.scale(out, 0.5F + 0.5F * out, 1);
            pose.translate(-station.edgeU, -station.middleV, 0);
            float[] b = layout.board();
            board(pose, buffers, b, station.boardW - 0.8F, station.boardW, light);
            for (int i = 0; i < options.size(); i++) tile(pose, buffers, i, at == i, light, mc);
            pose.popPose();
        }
        pose.popPose();
    }

    private void tile(PoseStack pose, MultiBufferSource buffers, int i, boolean hovered, int light, Minecraft mc) {
        float[] t = layout.tile(i);
        int lit = hovered ? LightTexture.FULL_BRIGHT : light;
        mark(pose, buffers, i == current ? CHOSEN : FRAME, t[0], t[1], station.boardW + 0.03F, Layout.TILE, i == current ? station.chosen : station.frame, lit);
        ItemStack stack = options.get(i).output();
        float size = 2.0F * (hovered ? 1.18F : 1);
        pose.pushPose();
        pose.translate(t[0], t[1], station.boardW + 0.5F);
        pose.pushPose();
        if (mc.getItemRenderer().getModel(stack, view.level(), null, 0).isGui3d()) {
            pose.scale(1.3F, 1.3F, 1.3F);
        }
        pose.scale(size, size, size);
        mc.getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, lit, OverlayTexture.NO_OVERLAY, pose, buffers, view.level(), i);
        pose.popPose();
        if (stack.getCount() > 1) {
            String count = Integer.toString(stack.getCount());
            pose.translate(0.95F, -0.55F, 1.4F);
            pose.scale(0.12F, -0.12F, 0.12F);
            float x = -mc.font.width(count);
            mc.font.drawInBatch(count, x + 1, 1, 0xFF3F3F3F, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
            pose.translate(0, 0, 0.3F);
            mc.font.drawInBatch(count, x, 0, 0xFFFFFFFF, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        }
        pose.popPose();
    }

    private static void mark(PoseStack pose, MultiBufferSource buffers, int drawing, float u, float v, float w, float size, int argb, int light) {
        VertexConsumer to = buffers.getBuffer(RenderType.entityTranslucent(MARKS));
        float h = size / 2, u0 = drawing / 3F, u1 = (drawing + 1) / 3F;
        vertex(to, pose, u - h, v - h, w, u0, 1, argb, light, 0, 0, 1);
        vertex(to, pose, u + h, v - h, w, u1, 1, argb, light, 0, 0, 1);
        vertex(to, pose, u + h, v + h, w, u1, 0, argb, light, 0, 0, 1);
        vertex(to, pose, u - h, v + h, w, u0, 0, argb, light, 0, 0, 1);
    }

    private void board(PoseStack pose, MultiBufferSource buffers, float[] b, float w0, float w1, int light) {
        TextureAtlasSprite s = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(station.board);
        VertexConsumer to = buffers.getBuffer(RenderType.entitySolid(TextureAtlas.LOCATION_BLOCKS));
        float wide = Math.min(1, (b[2] - b[0]) / 16), high = Math.min(1, (b[3] - b[1]) / 16), thick = (w1 - w0) / 16;
        face(to, pose, s, light, wide, high, 0, 0, 1, b[0], b[1], w1, b[2], b[1], w1, b[2], b[3], w1, b[0], b[3], w1);
        face(to, pose, s, light, wide, thick, 0, -1, 0, b[0], b[1], w0, b[2], b[1], w0, b[2], b[1], w1, b[0], b[1], w1);
        face(to, pose, s, light, wide, thick, 0, 1, 0, b[2], b[3], w0, b[0], b[3], w0, b[0], b[3], w1, b[2], b[3], w1);
        face(to, pose, s, light, high, thick, -1, 0, 0, b[0], b[3], w0, b[0], b[1], w0, b[0], b[1], w1, b[0], b[3], w1);
        face(to, pose, s, light, high, thick, 1, 0, 0, b[2], b[1], w0, b[2], b[3], w0, b[2], b[3], w1, b[2], b[1], w1);
    }

    private static void face(VertexConsumer to, PoseStack pose, TextureAtlasSprite s, int light, float wide, float high, float nx, float ny, float nz, float... p) {
        float[] us = {0, wide, wide, 0}, vs = {high, high, 0, 0};
        for (int i = 0; i < 4; i++) vertex(to, pose, p[i * 3], p[i * 3 + 1], p[i * 3 + 2], s.getU(us[i]), s.getV(vs[i]), 0xFFFFFFFF, light, nx, ny, nz);
    }

    private static void vertex(VertexConsumer to, PoseStack pose, float x, float y, float z, float u, float v, int argb, int light, float nx, float ny, float nz) {
        to.addVertex(pose.last(), x, y, z).setColor(argb).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose.last(), nx, ny, nz);
    }
}
