package local.rimtownqol.mixin;

import java.util.Map;
import local.rimtownqol.GlowModels;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.pepperbell.continuity.client.resource.BakedModelManagerReloadExtension$SpriteLoaderLoadContextImpl$EmissiveControlImpl", remap = false)
abstract class ContinuityGlowListMixin {
    @Inject(method = "setEmissiveIdMap", at = @At("HEAD"), remap = false)
    private void rimtownqol$remember(Map<ResourceLocation, ResourceLocation> sprites, CallbackInfo info) {
        GlowModels.found(sprites);
    }
}
