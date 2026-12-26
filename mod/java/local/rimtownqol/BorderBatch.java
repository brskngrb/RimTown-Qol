package local.rimtownqol;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;

/** Collects the item borders of the hotbar and draws them in one go, instead of four to eight draws per item. */
public final class BorderBatch {
    private static final ByteBufferBuilder MEMORY = new ByteBufferBuilder(16384);
    private static BufferBuilder open;

    public static void begin() {
        open = new BufferBuilder(MEMORY, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
    }

    /** False when nothing is being collected, so that the border has to be drawn right away. */
    public static boolean add(Matrix4f matrix, int z, int left, int top, int right, int bottom, int start, int end) {
        if (open == null) return false;
        open.addVertex(matrix, right, top, z).setColor(start);
        open.addVertex(matrix, left, top, z).setColor(start);
        open.addVertex(matrix, left, bottom, z).setColor(end);
        open.addVertex(matrix, right, bottom, z).setColor(end);
        return true;
    }

    public static void draw() {
        BufferBuilder done = open;
        open = null;
        MeshData mesh = done == null ? null : done.build();
        if (mesh == null) return;
        RenderSystem.enableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferUploader.drawWithShader(mesh);
        RenderSystem.disableBlend();
    }

    private BorderBatch() {}
}
