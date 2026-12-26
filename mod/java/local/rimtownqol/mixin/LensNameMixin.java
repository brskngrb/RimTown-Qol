package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import local.rimtownqol.LensName;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = {"dev.tc4port.thaumcraft.client.ThaumometerItemRenderer", "dev.tc4port.thaumcraft.client.ThaumometerHud"}, remap = false)
abstract class LensNameMixin {
    @ModifyExpressionValue(method = "*", at = @At(value = "INVOKE", target = "Ldev/tc4port/thaumcraft/data/ScanObservationData;targetName()Lnet/minecraft/network/chat/Component;"), remap = false)
    private static Component rimtownqol$realName(Component name) {
        return LensName.of(name);
    }
}
