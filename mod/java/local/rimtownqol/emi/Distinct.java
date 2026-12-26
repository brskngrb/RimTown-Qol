package local.rimtownqol.emi;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.jemi.JemiStack;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** What a list of accepted ingredients looks like once each thing is named only once. */
public final class Distinct {
    private static WeakReference<List<?>> last = new WeakReference<>(null);
    private static List<? extends EmiIngredient> answer = List.of();

    /** Asked every frame while a tooltip is open, always with the same list. */
    public static List<? extends EmiIngredient> of(List<? extends EmiIngredient> all) {
        if (last.get() == all) return answer;
        Set<Object> seen = new HashSet<>();
        List<EmiIngredient> kept = new ArrayList<>();
        for (EmiIngredient one : all) if (seen.add(looks(one))) kept.add(one);
        answer = kept.size() == all.size() ? all : kept;
        last = new WeakReference<>(all);
        return answer;
    }

    /** Things of other mods, such as aspects, carry their amount themselves and do not tell EMI about it. */
    private static Object looks(EmiIngredient one) {
        if (one instanceof JemiStack<?> stack) return List.of(stack.ingredient, stack.getAmount());
        if (one instanceof EmiStack stack) return List.of(stack.getKey(), stack.getComponentChanges(), stack.getAmount(), stack.getChance());
        return List.of(one, one.getAmount(), one.getChance());
    }

    private Distinct() {}
}
