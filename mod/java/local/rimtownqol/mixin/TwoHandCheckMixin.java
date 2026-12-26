package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import local.rimtownqol.Tweaks;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

/** Better Combat looks up both weapons whenever any equipment slot is read, though the answer only affects the off hand. */
@Mixin(Player.class)
abstract class TwoHandCheckMixin {
    @WrapMethod(method = "getItemBySlot")
    private ItemStack rimtownqol$offhandOnly(EquipmentSlot slot, Operation<ItemStack> original) {
        if (!Tweaks.ON || !((Player) (Object) this).level().isClientSide) return original.call(slot);
        Thread before = Tweaks.noWeapons;
        Tweaks.noWeapons = slot == EquipmentSlot.OFFHAND ? null : Thread.currentThread();
        try { return original.call(slot); } finally { Tweaks.noWeapons = before; }
    }
}
