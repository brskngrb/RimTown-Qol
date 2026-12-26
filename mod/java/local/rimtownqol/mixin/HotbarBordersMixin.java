package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import local.rimtownqol.BorderBatch;
import local.rimtownqol.Tweaks;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Gui.class)
abstract class HotbarBordersMixin {
    @WrapMethod(method = "renderItemHotbar")
    private void rimtownqol$together(GuiGraphics graphics, DeltaTracker time, Operation<Void> original) {
        if (!Tweaks.ON || !ModList.get().isLoaded("itemborders")) { original.call(graphics, time); return; }
        BorderBatch.begin();
        try { original.call(graphics, time); } finally { BorderBatch.draw(); }
    }
}
