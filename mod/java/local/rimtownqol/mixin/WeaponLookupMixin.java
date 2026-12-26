package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import local.rimtownqol.Tweaks;
import net.bettercombat.api.WeaponAttributes;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** The other half of TwoHandCheckMixin. */
@Pseudo
@Mixin(targets = "net.bettercombat.logic.WeaponRegistry", remap = false)
abstract class WeaponLookupMixin {
    @WrapMethod(method = "getAttributes(Lnet/minecraft/world/item/ItemStack;)Lnet/bettercombat/api/WeaponAttributes;", remap = false)
    private static WeaponAttributes rimtownqol$notNeeded(ItemStack stack, Operation<WeaponAttributes> original) {
        Thread quiet = Tweaks.noWeapons;
        return quiet != null && quiet == Thread.currentThread() ? null : original.call(stack);
    }
}
