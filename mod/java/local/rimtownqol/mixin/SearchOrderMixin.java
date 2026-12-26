package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.emi.emi.api.stack.EmiIngredient;
import java.util.Collection;
import java.util.List;
import local.rimtownqol.emi.BreakSearch;
import local.rimtownqol.emi.InfusionSearch;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Orders the results of a search with a "," or "'" word. */
@Pseudo
@Mixin(targets = "dev.emi.emi.search.EmiSearch$SearchWorker", remap = false)
abstract class SearchOrderMixin {
    @Shadow(remap = false) @Final private String query;

    @Inject(method = "run", at = @At("HEAD"), remap = false)
    private void rimtownqol$begin(CallbackInfo info) {
        if (ModList.get().isLoaded("thaumcraft")) { BreakSearch.begin(query); InfusionSearch.begin(query); }
    }

    @WrapOperation(method = "run", at = @At(value = "INVOKE", target = "Ljava/util/List;copyOf(Ljava/util/Collection;)Ljava/util/List;"), remap = false)
    private List<EmiIngredient> rimtownqol$likeliestFirst(Collection<EmiIngredient> found, Operation<List<EmiIngredient>> original) {
        List<EmiIngredient> list = original.call(found);
        return ModList.get().isLoaded("thaumcraft") ? InfusionSearch.sort(query, BreakSearch.sort(query, list)) : list;
    }
}
