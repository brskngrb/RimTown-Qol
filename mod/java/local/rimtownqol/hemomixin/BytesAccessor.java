package local.rimtownqol.hemomixin;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ByteBufferBuilder.class)
public interface BytesAccessor {
    @Accessor("pointer") long rimtownqol$pointer();
    @Accessor("writeOffset") int rimtownqol$end();
    @Accessor("nextResultOffset") int rimtownqol$start();
}
