package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.handler.EmiCraftContext;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.Widget;
import dev.emi.emi.jemi.impl.JemiRecipeLayoutBuilder;
import dev.emi.emi.jemi.impl.JemiRecipeSlotsView;
import dev.emi.emi.jemi.widget.JemiSlotWidget;
import java.util.List;
import local.rimtownqol.emi.MissingAmounts;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Missing ingredients are marked at the slot showing the very same ingredient object. Pages made for JEI build new
 * objects for their slots, so every mark ended up at (0, 0): find the slot by its role and contents instead.
 */
@Pseudo
@Mixin(targets = "dev.emi.emi.jemi.JemiRecipeHandler", remap = false)
abstract class JemiMissingMixin {
    @WrapOperation(method = "addIngredients", at = @At(value = "INVOKE", target = "Ldev/emi/emi/jemi/impl/JemiRecipeLayoutBuilder;addSlot(Lmezz/jei/api/recipe/RecipeIngredientRole;II)Lmezz/jei/api/gui/builder/IRecipeSlotBuilder;"), remap = false)
    private static IRecipeSlotBuilder rimtownqol$place(JemiRecipeLayoutBuilder builder, RecipeIngredientRole role, int x, int y, Operation<IRecipeSlotBuilder> original,
            @Local(argsOnly = true, ordinal = 0) List<SlotWidget> widgets, @Local EmiIngredient ingredient) {
        if (x == 0 && y == 0 && !ingredient.isEmpty()) {
            for (SlotWidget widget : widgets) {
                if (!(widget instanceof JemiSlotWidget slot) || slot.slot.role != role || !EmiIngredient.areEqual(slot.getStack(), ingredient)) continue;
                int left = slot.getBounds().x(), top = slot.getBounds().y();
                // Each of several slots with the same contents is used once, in order.
                if (builder.slots.stream().anyMatch(used -> used.x == left && used.y == top)) continue;
                return original.call(builder, role, left, top);
            }
        }
        return original.call(builder, role, x, y);
    }

    @Inject(method = "render", at = @At(value = "INVOKE", target = "Ldev/emi/emi/jemi/impl/JemiRecipeSlotsView;getSlotViews()Ljava/util/List;", ordinal = 1), remap = false)
    private void rimtownqol$amounts(EmiRecipe recipe, EmiCraftContext<?> context, List<Widget> widgets, GuiGraphics graphics, CallbackInfo info, @Local JemiRecipeSlotsView view, @Local IRecipeTransferError error) {
        if (error.getType() == IRecipeTransferError.Type.USER_FACING) MissingAmounts.mark(context.getScreenHandler(), view);
    }
}
