package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.rimtownqol.SlotBatch;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Backpacks and storage blocks draw their screen themselves, so nothing that helps the game's own screens reaches them. */
@Pseudo
@Mixin(targets = "net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase", remap = false)
abstract class StorageSlotsMixin {
    @WrapMethod(method = "renderStorageInventorySlots(Lnet/minecraft/client/gui/GuiGraphics;IIZ)V", remap = false, require = 0)
    private void rimtownqol$storage(GuiGraphics graphics, int mouseX, int mouseY, boolean hover, Operation<Void> original) {
        SlotBatch.begin(graphics);
        try { original.call(graphics, mouseX, mouseY, hover); } finally { SlotBatch.end(graphics); }
    }

    @Inject(method = "renderSuper", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;translate(DDD)V", ordinal = 0, shift = At.Shift.AFTER, remap = false), remap = false, require = 0)
    private void rimtownqol$playerSlots(GuiGraphics graphics, int mouseX, int mouseY, float partial, CallbackInfo info) { SlotBatch.begin(graphics); }

    @Inject(method = "renderSuper", at = @At(value = "INVOKE", target = "Lnet/p3pp3rf1y/sophisticatedcore/client/gui/StorageScreenBase;renderLabels(Lnet/minecraft/client/gui/GuiGraphics;II)V", remap = false), remap = false, require = 0)
    private void rimtownqol$playerSlotsDone(GuiGraphics graphics, int mouseX, int mouseY, float partial, CallbackInfo info) { SlotBatch.end(graphics); }

    /** The light over the slot under the mouse belongs on top of its item. */
    @WrapOperation(method = {"renderSuper", "renderStorageInventorySlots(Lnet/minecraft/client/gui/GuiGraphics;IIZ)V"}, at = @At(value = "INVOKE", target = "Lnet/p3pp3rf1y/sophisticatedcore/client/gui/StorageScreenBase;renderSlotHighlight(Lnet/minecraft/client/gui/GuiGraphics;IIII)V", remap = false), remap = false, require = 0)
    private void rimtownqol$highlight(GuiGraphics graphics, int x, int y, int z, int color, Operation<Void> original) {
        SlotBatch.end(graphics);
        original.call(graphics, x, y, z, color);
        SlotBatch.begin(graphics);
    }
}
