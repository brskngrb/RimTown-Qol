package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.function.Consumer;
import net.darkhax.enchdesc.common.api.ContextProvider;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Enchantment Descriptions leaves a mark on the enchantments of an item to have them explained. Astral Sorcery then shows
 * a changed copy of them instead, without the mark, so nothing was ever explained. This marks what is really shown.
 */
@Mixin(ItemStack.class)
abstract class EnchantmentNotesMixin {
    @WrapOperation(method = "addToTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/component/TooltipProvider;addToTooltip(Lnet/minecraft/world/item/Item$TooltipContext;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;)V"))
    private void rimtownqol$markShown(TooltipProvider shown, Item.TooltipContext context, Consumer<Component> lines, TooltipFlag flag, Operation<Void> original, @Local(argsOnly = true) DataComponentType<?> type) {
        if (shown instanceof ContextProvider copy && copy.enchdesc$getStack().isEmpty()
                && ((ItemStack) (Object) this).get(type) instanceof ContextProvider own && own != copy)
            copy.enchdesc$setStack(own.enchdesc$getStack()); // the copy is made anew each time, so the mark goes with it
        original.call(shown, context, lines, flag);
    }
}
