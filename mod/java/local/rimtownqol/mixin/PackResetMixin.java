package local.rimtownqol.mixin;

import local.rimtownqol.ResetNotice;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Here Minecraft gives up on the resource packs and overwrites options.txt. */
@Mixin(Minecraft.class)
abstract class PackResetMixin {
    @Inject(method = "clearResourcePacksOnError", at = @At("HEAD"))
    private void rimtownqol$keepOptions(CallbackInfo info) { ResetNotice.beforeReset(); }
}
