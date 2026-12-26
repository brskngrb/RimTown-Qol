package local.rimtownqol.mixin;

import local.rimtownqol.Risk;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Turns min(5, instability / 2) into the plain instability. All three must apply, or none does. */
@Pseudo
@Mixin(targets = "dev.tc4port.thaumcraft.compat.jei.InfusionRecipeCategory", remap = false)
abstract class JeiRiskMixin {
    @ModifyConstant(method = "draw(Ljava/lang/Object;Lmezz/jei/api/gui/ingredient/IRecipeSlotsView;Lnet/minecraft/client/gui/GuiGraphics;DD)V", constant = @Constant(intValue = 5, ordinal = 0), require = 1, remap = false)
    private int rimtownqol$noLimit(int limit) {
        return Integer.MAX_VALUE;
    }

    @ModifyConstant(method = "draw(Ljava/lang/Object;Lmezz/jei/api/gui/ingredient/IRecipeSlotsView;Lnet/minecraft/client/gui/GuiGraphics;DD)V", constant = @Constant(intValue = 2, ordinal = 1), require = 1, remap = false)
    private int rimtownqol$noHalving(int divisor) {
        return 1;
    }

    @Redirect(method = "draw(Ljava/lang/Object;Lmezz/jei/api/gui/ingredient/IRecipeSlotsView;Lnet/minecraft/client/gui/GuiGraphics;DD)V", at = @At(value = "INVOKE", ordinal = 1, remap = false,
            target = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;)Lnet/minecraft/network/chat/MutableComponent;"), require = 1, remap = false)
    private MutableComponent rimtownqol$number(String key) {
        return Risk.text(key);
    }
}
