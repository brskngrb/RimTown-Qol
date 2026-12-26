package local.rimtownqol;

import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11C;
import org.lwjgl.opengl.GL15C;
import org.lwjgl.opengl.GL30C;
import org.lwjgl.opengl.GL32C;
import org.lwjgl.opengl.GL43C;
import org.lwjgl.opengl.GL45C;

/** /rimtownqol vram: asks the graphics driver what every texture and buffer of the game takes, and writes it to logs/. */
final class VramReport {
    private record Item(long bytes, String text) {}

    static void start() {
        NeoForge.EVENT_BUS.addListener((RegisterClientCommandsEvent e) -> e.getDispatcher().register(Commands.literal(RimTownQoL.ID).then(Commands.literal("vram").executes(c -> {
            String said;
            try { said = write(); } catch (Exception x) { said = "RimTownQoL: " + x; }
            c.getSource().sendSystemMessage(Component.literal(said));
            return 1;
        }))));
    }

    private static String write() throws Exception {
        RenderSystem.assertOnRenderThread();
        if (!GL.getCapabilities().OpenGL45) return "RimTownQoL: OpenGL 4.5 is needed for this";
        Map<Integer, String> names = names();
        List<Item> textures = new ArrayList<>(), buffers = new ArrayList<>(), targets = new ArrayList<>();
        Map<String, long[]> groups = new TreeMap<>();
        long t = 0, b = 0, r = 0;
        for (int id = 1, missed = 0; missed < 20000; id++) {
            if (!GL11C.glIsTexture(id)) { missed++; continue; }
            missed = 0;
            int target = GL45C.glGetTextureParameteri(id, GL45C.GL_TEXTURE_TARGET), top = Math.min(GL45C.glGetTextureParameteri(id, GL30C.GL_TEXTURE_MAX_LEVEL), 15);
            if (target == GL32C.GL_TEXTURE_BUFFER || target == 0) continue;
            long bytes = 0; int w = level(id, 0, GL11C.GL_TEXTURE_WIDTH), h = level(id, 0, GL11C.GL_TEXTURE_HEIGHT), d = level(id, 0, 0x8071), levels = 0;
            for (int l = 0; l <= top; l++) {
                long texels = (long) level(id, l, GL11C.GL_TEXTURE_WIDTH) * level(id, l, GL11C.GL_TEXTURE_HEIGHT) * Math.max(1, level(id, l, 0x8071));
                if (texels == 0) break;
                levels++;
                if (level(id, l, 0x86A1) != 0) { bytes += level(id, l, 0x86A0); continue; }
                int bits = 0;
                for (int channel : new int[]{0x805C, 0x805D, 0x805E, 0x805F, 0x884A, 0x88F1}) bits += level(id, l, channel);
                if (bits == 24) bits = 32;
                bytes += texels * bits / 8 * Math.max(1, level(id, l, 0x9106));
            }
            if (target == 0x8513) bytes *= 6;
            t += bytes;
            String name = names.get(id), label = GL43C.glGetObjectLabel(GL11C.GL_TEXTURE, id);
            if (name == null) name = label.isEmpty() ? "?" : "[" + label + "]";
            textures.add(new Item(bytes, w + "x" + h + (d > 1 ? "x" + d : "") + " levels " + levels + " format 0x" + Integer.toHexString(level(id, 0, GL11C.GL_TEXTURE_INTERNAL_FORMAT)) + " #" + id + " " + name));
            long[] g = groups.computeIfAbsent(name.equals("?") ? "(unnamed " + w + "x" + h + ")" : name.replaceFirst("(:[^/]*/[^/]*).*", "$1"), k -> new long[2]);
            g[0] += bytes; g[1]++;
        }
        for (int id = 1, missed = 0; missed < 20000; id++) {
            if (!GL15C.glIsBuffer(id)) { missed++; continue; }
            missed = 0;
            long bytes = GL45C.glGetNamedBufferParameteri64(id, GL15C.GL_BUFFER_SIZE);
            b += bytes;
            buffers.add(new Item(bytes, "buffer #" + id + " " + GL43C.glGetObjectLabel(GL43C.GL_BUFFER, id)));
        }
        for (int id = 1, missed = 0; missed < 5000; id++) {
            if (!GL30C.glIsRenderbuffer(id)) { missed++; continue; }
            missed = 0;
            int w = GL45C.glGetNamedRenderbufferParameteri(id, GL30C.GL_RENDERBUFFER_WIDTH), h = GL45C.glGetNamedRenderbufferParameteri(id, GL30C.GL_RENDERBUFFER_HEIGHT);
            long bytes = 4L * w * h * Math.max(1, GL45C.glGetNamedRenderbufferParameteri(id, GL30C.GL_RENDERBUFFER_SAMPLES));
            r += bytes;
            targets.add(new Item(bytes, "renderbuffer #" + id + " " + w + "x" + h));
        }
        while (GL11C.glGetError() != 0) {}
        String sum = String.format("textures %s MB (%d), buffers %s MB (%d), renderbuffers %s MB (%d)", mb(t), textures.size(), mb(b), buffers.size(), mb(r), targets.size());
        StringBuilder out = new StringBuilder(sum).append("\n\n== by kind\n");
        groups.entrySet().stream().sorted((x, y) -> Long.compare(y.getValue()[0], x.getValue()[0])).limit(80).forEach(g -> out.append(mb(g.getValue()[0])).append(" MB  ").append(g.getValue()[1]).append(" x ").append(g.getKey()).append('\n'));
        list(out, "textures", textures, 400); list(out, "buffers", buffers, 80); list(out, "renderbuffers", targets, 40);
        Path file = FMLPaths.GAMEDIR.get().resolve("logs").resolve("rimtownqol-vram.txt");
        Files.writeString(file, out);
        return "RimTownQoL: " + sum + " -> logs/rimtownqol-vram.txt";
    }

    private static int level(int id, int level, int what) { return GL45C.glGetTextureLevelParameteri(id, level, what); }

    private static String mb(long bytes) { return String.format("%.1f", bytes / 1048576.0); }

    private static void list(StringBuilder out, String title, List<Item> items, int most) {
        out.append("\n== largest ").append(title).append('\n');
        items.stream().sorted(Comparator.comparingLong(Item::bytes).reversed()).limit(most).forEach(i -> out.append(mb(i.bytes)).append(" MB  ").append(i.text).append('\n'));
    }

    /** The names under which the game knows its textures; reading an id must not create one. */
    private static Map<Integer, String> names() throws Exception {
        Field paths = TextureManager.class.getDeclaredField("byPath"), number = AbstractTexture.class.getDeclaredField("id");
        paths.setAccessible(true); number.setAccessible(true);
        Map<Integer, String> names = new HashMap<>();
        for (var e : ((Map<ResourceLocation, AbstractTexture>) paths.get(Minecraft.getInstance().getTextureManager())).entrySet()) names.put(number.getInt(e.getValue()), e.getKey().toString());
        names.put(Minecraft.getInstance().getMainRenderTarget().getColorTextureId(), "main screen colour");
        names.put(Minecraft.getInstance().getMainRenderTarget().getDepthTextureId(), "main screen depth");
        TargetOwners.name(names);
        return names;
    }

    private VramReport() {}
}
