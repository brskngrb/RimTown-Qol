package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.emi.emi.search.Query;
import java.util.List;
import java.util.function.Function;
import local.rimtownqol.emi.BreakSearch;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Teaches EMI's search the "," word. */
@Pseudo
@Mixin(targets = "dev.emi.emi.search.EmiSearch$CompiledQuery", remap = false)
abstract class SearchWordMixin {
    @WrapMethod(method = "addQuery", remap = false)
    private static void rimtownqol$deconstruction(String word, boolean negated, List<Query> queries, Function<String, Query> normal, Function<String, Query> regex, Operation<Void> original) {
        if (!BreakSearch.is(word) || !ModList.get().isLoaded("thaumcraft")) { original.call(word, negated, queries, normal, regex); return; }
        Query query = new BreakSearch.Word(word);
        query.negated = negated;
        queries.add(query);
    }
}
