package local.rimtownqol.hemomixin;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.VertexFormat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BufferBuilder.class)
public interface BuilderAccessor {
    @Accessor("buffer") ByteBufferBuilder rimtownqol$buffer();
    @Accessor("vertices") int rimtownqol$vertices();
    @Accessor("format") VertexFormat rimtownqol$format();
    @Accessor("building") boolean rimtownqol$building();
}
