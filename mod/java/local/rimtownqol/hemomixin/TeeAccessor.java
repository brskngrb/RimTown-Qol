package local.rimtownqol.hemomixin;

import breenihilation.hemodynamics.client.render.BloodVertexTee;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = BloodVertexTee.class, remap = false)
public interface TeeAccessor {
    @Accessor("source") MultiBufferSource rimtownqol$source();
    @Accessor("layer") RenderType rimtownqol$layer();
    @Accessor("primary") VertexConsumer rimtownqol$primary();
    @Accessor("primary") void rimtownqol$primary(VertexConsumer now);
    @Accessor("copies") VertexConsumer[] rimtownqol$copies();
}
