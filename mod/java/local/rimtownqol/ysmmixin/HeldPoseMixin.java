package local.rimtownqol.ysmmixin;

import com.elfmcys.yesstevemodel.O0OOoooOOoOo0O00O0oOoo0O;
import com.elfmcys.yesstevemodel.Oo0Oo0O0OoOoO0oooO00O0o0;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.rimtownqol.ysm.PosedModel;
import local.rimtownqol.ysm.YsmLooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Between animating and drawing a player, the arms take the pose of the held weapon; the animation gets its bones back after. */
@Pseudo
@Mixin(targets = "com.elfmcys.yesstevemodel.OO0OOoo0ooooOoO0O0o00Ooo", remap = false)
abstract class HeldPoseMixin {
    private static final String DRAW = "oOo0OO0O0o000OO0O000oo0o(Lcom/elfmcys/yesstevemodel/O0OOoooOOoOo0O00O0oOoo0O;Lnet/minecraft/resources/ResourceLocation;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";

    @WrapOperation(method = DRAW, at = @At(value = "INVOKE", target = "Lcom/elfmcys/yesstevemodel/O0OOoooOOoOo0O00O0oOoo0O;oOoo00O0o0oO0o0oO00OO0O0(F)Lcom/elfmcys/yesstevemodel/Oo0Oo0O0OoOoO0oooO00O0o0;"), remap = false)
    private Oo0Oo0O0OoOoO0oooO00O0o0<?> rimtownqol$pose(O0OOoooOOoOo0O00O0oOoo0O<?> player, float partial, Operation<Oo0Oo0O0OoOoO0oooO00O0o0<?>> animate) {
        var frame = animate.call(player, partial);
        if (frame != null) { PosedModel.pose(player); YsmLooks.cut(player); }
        return frame;
    }

    @Inject(method = DRAW, at = @At("RETURN"), remap = false)
    private void rimtownqol$restore(CallbackInfo info) { PosedModel.restoreDrawn(); }
}
