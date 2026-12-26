package local.rimtownqol.mixin;

import local.rimtownqol.GlowModels;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * One mod shipping an OptiFine emissive.properties makes Continuity wrap every model in the game. Thaumcraft casts its
 * machine models to its own class and crashes on the wrapper, so its models stay bare. Other models are only wrapped when
 * they really use a glowing texture: the wrapper takes every quad through a slower path.
 */
@Pseudo
@Mixin(targets = "me.pepperbell.continuity.client.resource.ModelWrappingHandler", remap = false)
abstract class ContinuityWrapMixin {
    @Shadow(remap = false) @Final private boolean wrapEmissive;
    /** Baking can run on several threads. */
    @Unique private static final ThreadLocal<Boolean> rimtownqol$glows = ThreadLocal.withInitial(() -> true);

    @Inject(method = "wrap", at = @At("HEAD"), cancellable = true, remap = false)
    private void rimtownqol$keepThaumcraft(BakedModel model, ResourceLocation id, ModelResourceLocation top, CallbackInfoReturnable<BakedModel> info) {
        if (model != null && model.getClass().getName().startsWith("dev.tc4port.")) info.setReturnValue(model);
        else rimtownqol$glows.set(!wrapEmissive || GlowModels.needsGlow(model, id, top));
    }

    @Redirect(method = "wrap", at = @At(value = "FIELD", target = "Lme/pepperbell/continuity/client/resource/ModelWrappingHandler;wrapEmissive:Z", opcode = Opcodes.GETFIELD, remap = false), remap = false)
    private boolean rimtownqol$onlyGlowing(@Coerce Object self) {
        return wrapEmissive && rimtownqol$glows.get();
    }
}
