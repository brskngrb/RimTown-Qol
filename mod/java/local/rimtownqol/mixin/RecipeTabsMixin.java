package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import java.util.List;
import java.util.Map;
import local.rimtownqol.emi.RecipeTabs;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Puts EMI's recipe tabs in the player's order. */
@Pseudo
@Mixin(targets = "dev.emi.emi.screen.RecipeScreen")
abstract class RecipeTabsMixin {
    @ModifyExpressionValue(method = "init", at = @At(value = "INVOKE", target = "Ljava/util/stream/Stream;toList()Ljava/util/List;", remap = false))
    private List<Map.Entry<EmiRecipeCategory, List<EmiRecipe>>> rimtownqol$order(List<Map.Entry<EmiRecipeCategory, List<EmiRecipe>>> tabs) {
        return RecipeTabs.sorted(tabs);
    }

    @ModifyExpressionValue(method = "render", at = @At(value = "INVOKE", target = "Ldev/emi/emi/api/recipe/EmiRecipeCategory;getTooltip()Ljava/util/List;", remap = false))
    private List<ClientTooltipComponent> rimtownqol$hint(List<ClientTooltipComponent> lines) {
        return RecipeTabs.hint(lines);
    }
}
