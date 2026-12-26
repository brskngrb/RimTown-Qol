package local.rimtownqol;

import dev.tc4port.thaumcraft.api.aspect.AspectId;
import dev.tc4port.thaumcraft.api.aspect.AspectList;
import dev.tc4port.thaumcraft.api.aspect.AspectQueryApi;
import dev.tc4port.thaumcraft.aspect.AspectCatalog;
import dev.tc4port.thaumcraft.common.TCGameplayParameters;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/**
 * What a deconstruction table can make of an item. It breaks the aspects down to primal ones; their sum decides whether
 * anything comes out at all, and then every kind is equally likely, however much of it there is.
 */
public record BreakOdds(List<Primal> primals, int total, double success) {
    public record Primal(AspectId aspect, int amount) {}

    public static BreakOdds of(ItemStack stack) {
        AspectList list = AspectCatalog.reduceToPrimals(new AspectList(AspectQueryApi.item(stack).amounts()), false);
        List<Primal> primals = list.aspectsSortedByAmount().stream().map(a -> new Primal(a, list.amount(a))).toList();
        int bound = Math.max(1, TCGameplayParameters.MACHINES_DECONSTRUCTION_TABLE_LOSS_ROLL_BOUND.intValue());
        return new BreakOdds(primals, list.visSize(), primals.isEmpty() ? 0 : Math.min(1, list.visSize() / (double) bound));
    }

    public double each() {
        return primals.isEmpty() ? 0 : success / primals.size();
    }

    /** How many of the wanted kinds are in it. */
    public int kinds(java.util.Set<AspectId> wanted) {
        int n = 0;
        for (Primal primal : primals) if (wanted.contains(primal.aspect())) n++;
        return n;
    }

    static String percent(double chance) {
        double p = chance * 100;
        return p == Math.rint(p) || p >= 99.95 ? Math.round(p) + "%" : String.format(java.util.Locale.ROOT, "%.1f%%", p);
    }
}
