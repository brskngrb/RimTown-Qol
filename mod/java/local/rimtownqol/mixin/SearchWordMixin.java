package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.emi.emi.search.Query;
import java.util.List;
import java.util.function.Function;
import local.rimtownqol.Feature;
import local.rimtownqol.emi.BreakSearch;
import local.rimtownqol.emi.InfusionSearch;
import local.rimtownqol.emi.InfusionWords;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Teaches EMI's search the "," and "'" words. */
@Pseudo
@Mixin(targets = "dev.emi.emi.search.EmiSearch$CompiledQuery", remap = false)
abstract class SearchWordMixin {
    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Ljava/util/regex/Pattern;matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;"), remap = false)
    private CharSequence rimtownqol$onePhrase(CharSequence search) {
        return Feature.INFUSION_SEARCH.on() && ModList.get().isLoaded("thaumcraft") ? InfusionWords.join(search.toString()) : search;
    }

    @WrapMethod(method = "addQuery", remap = false)
    private static void rimtownqol$deconstruction(String word, boolean negated, List<Query> queries, Function<String, Query> normal, Function<String, Query> regex, Operation<Void> original) {
        boolean infusion = Feature.INFUSION_SEARCH.on() && InfusionWords.is(word);
        if (!infusion && !BreakSearch.is(word) || !ModList.get().isLoaded("thaumcraft")) { original.call(word, negated, queries, normal, regex); return; }
        Query query = infusion ? new InfusionSearch.Word(word) : new BreakSearch.Word(word);
        query.negated = negated;
        queries.add(query);
    }
}
