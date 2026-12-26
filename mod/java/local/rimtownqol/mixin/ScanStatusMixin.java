package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import local.rimtownqol.ScanStatus;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "dev.rndmorris.salisarcana.client.InventoryScanner", remap = false)
abstract class ScanStatusMixin {
    @Shadow(remap = false) private static boolean attempted;

    @ModifyReturnValue(method = "subject", at = @At("RETURN"), remap = false)
    private static Slot rimtownqol$status(Slot slot) {
        return ScanStatus.check(slot, attempted);
    }
}
