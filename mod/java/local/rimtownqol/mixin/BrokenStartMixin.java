package local.rimtownqol.mixin;

import net.minecraft.client.Options;
import net.neoforged.fml.ModLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** After a mod failed to load, no mod may register its keys or resource packs: saving would leave them out of options.txt. */
@Mixin(Options.class)
abstract class BrokenStartMixin {
    @Inject(method = "save", at = @At("HEAD"), cancellable = true)
    private void rimtownqol$leaveFile(CallbackInfo info) { if (ModLoader.hasErrors()) info.cancel(); }
}
