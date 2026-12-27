package local.rimtownqol.hemo;

import breenihilation.hemodynamics.client.render.BloodVertexTee;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import local.rimtownqol.hemomixin.BuilderAccessor;
import local.rimtownqol.hemomixin.BytesAccessor;
import local.rimtownqol.hemomixin.TeeAccessor;

/** Lets YSM write into the buffer itself, and gives Hemodynamics the faces from there afterwards. */
public final class ReadBack {
    /** What draws blood on faces that lie in memory. */
    public interface Reader {
        /** Whether it can, and has all it draws into at hand, so that nothing that is being written gets finished meanwhile. */
        boolean rimtownqol$ready();

        /** @param at the first corner @param place where in each corner its place on the texture is */
        void rimtownqol$read(long at, int corners, int size, int place);
    }

    public static volatile boolean on = true;
    private static BufferBuilder into;
    private static Reader reader;
    private static int from;

    private ReadBack() {}

    public static VertexConsumer before(VertexConsumer to) {
        reader = null;
        into = null;
        if (!on || !(to instanceof BloodVertexTee)) return to;
        TeeAccessor tee = (TeeAccessor) to;
        VertexConsumer[] copies = tee.rimtownqol$copies();
        if (copies.length != 1 || !(copies[0] instanceof Reader r) || !r.rimtownqol$ready()) return to;
        VertexConsumer plain = BloodVertexTee.live(tee.rimtownqol$primary(), tee.rimtownqol$source(), tee.rimtownqol$layer());
        tee.rimtownqol$primary(plain);
        // Asked again: getting that one may have finished one of the others.
        if (plain.getClass() != BufferBuilder.class || !r.rimtownqol$ready() || !((BuilderAccessor) plain).rimtownqol$building()) return to;
        VertexFormat format = ((BuilderAccessor) plain).rimtownqol$format();
        if (format.getOffset(VertexFormatElement.POSITION) != 0 || format.getOffset(VertexFormatElement.UV0) < 0) return to;
        into = (BufferBuilder) plain;
        reader = r;
        from = ((BuilderAccessor) plain).rimtownqol$vertices();
        return plain;
    }

    public static void after() {
        Reader r = reader;
        if (r == null) return;
        BuilderAccessor plain = (BuilderAccessor) into;
        reader = null;
        into = null;
        int all = plain.rimtownqol$vertices(), size = plain.rimtownqol$format().getVertexSize(), corners = all - from;
        BytesAccessor bytes = (BytesAccessor) plain.rimtownqol$buffer();
        if (corners <= 0) return;
        if (bytes.rimtownqol$end() - bytes.rimtownqol$start() != (long) all * size) {
            on = false;
            HemoYsm.LOG.warn("YSM leaves its buffer in another state than expected, so blood is drawn the slow way");
            return;
        }
        r.rimtownqol$read(bytes.rimtownqol$pointer() + bytes.rimtownqol$end() - (long) corners * size, corners, size, plain.rimtownqol$format().getOffset(VertexFormatElement.UV0));
    }
}
