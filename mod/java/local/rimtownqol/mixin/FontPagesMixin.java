package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import local.rimtownqol.FontPages;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.client.gui.font.FontTexture;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(FontSet.class)
abstract class FontPagesMixin {
    @Shadow @Final private ResourceLocation name;
    @Shadow @Final private List<FontTexture> textures;

    @WrapOperation(method = "stitch", at = @At(value = "NEW", target = "(Lnet/minecraft/client/gui/font/GlyphRenderTypes;Z)Lnet/minecraft/client/gui/font/FontTexture;"))
    private FontTexture rimtownqol$smallFirst(GlyphRenderTypes types, boolean colored, Operation<FontTexture> original) {
        return FontPages.make(name.toString(), textures.isEmpty(), () -> original.call(types, colored));
    }
}
