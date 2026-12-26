package local.rimtownqol.mixin;

import dev.emi.emi.api.stack.EmiIngredient;
import java.util.List;
import local.rimtownqol.emi.Distinct;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Pages that cycle through many items repeat the other slots to keep in step; the "accepts" tooltip then listed 8, 16, 24 over and over. */
@Pseudo
@Mixin(targets = "dev.emi.emi.api.stack.ListEmiIngredient", remap = false)
abstract class AcceptsTooltipMixin {
    @ModifyArg(method = "getTooltip", at = @At(value = "INVOKE", target = "Ldev/emi/emi/screen/tooltip/IngredientTooltipComponent;<init>(Ljava/util/List;)V"), remap = false)
    private List<? extends EmiIngredient> rimtownqol$once(List<? extends EmiIngredient> ingredients) {
        return Distinct.of(ingredients);
    }
}
