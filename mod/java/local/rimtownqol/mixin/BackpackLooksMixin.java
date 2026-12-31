package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.rimtownqol.BackpackLooks;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackRenderInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Everything that draws a backpack: its model, the item shown on it, and what its upgrades do. */
@Pseudo
@Mixin(targets = {
    "net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackDynamicModel$BackpackItemOverrideList",
    "net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackItemStackRenderer",
    "net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackLayerRenderer"
}, remap = false)
abstract class BackpackLooksMixin {
    @WrapOperation(method = {"resolve", "renderByItem", "renderBackpack"}, at = @At(value = "INVOKE", target = "Lnet/p3pp3rf1y/sophisticatedbackpacks/backpack/wrapper/BackpackRenderInfo;fromPhysicalStack(Lnet/minecraft/world/item/ItemStack;)Lnet/p3pp3rf1y/sophisticatedbackpacks/backpack/wrapper/BackpackRenderInfo;", remap = false), remap = false, require = 0)
    private static BackpackRenderInfo rimtownqol$known(ItemStack backpack, Operation<BackpackRenderInfo> original) { return BackpackLooks.of(backpack, original); }
}
