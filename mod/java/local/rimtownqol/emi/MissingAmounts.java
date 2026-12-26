package local.rimtownqol.emi;

import dev.emi.emi.jemi.impl.JemiRecipeSlot;
import dev.emi.emi.jemi.impl.JemiRecipeSlotsView;
import java.util.ArrayList;
import java.util.List;
import local.rimtownqol.Shares;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** JEI only marks ingredients of which there is none at all. This also marks slots there are not enough items for. */
public final class MissingAmounts {
    private static final int RED = 0x66FF0000;

    public static void mark(AbstractContainerMenu menu, JemiRecipeSlotsView view) {
        List<ItemStack> held = new ArrayList<>();
        for (Slot slot : menu.slots) if (slot.hasItem() && !(slot instanceof ResultSlot)) held.add(slot.getItem());
        List<JemiRecipeSlot> slots = new ArrayList<>();
        List<List<ItemStack>> wanted = new ArrayList<>();
        for (Object each : view.getSlotViews()) {
            if (!(each instanceof JemiRecipeSlot slot) || slot.role != RecipeIngredientRole.INPUT || slot.isEmpty() || slot.x == 0 && slot.y == 0) continue;
            List<ItemStack> items = slot.getIngredients(VanillaTypes.ITEM_STACK).toList();
            if (items.isEmpty()) continue; // aspects and the like
            slots.add(slot);
            wanted.add(items);
        }
        boolean[][] fits = new boolean[slots.size()][held.size()];
        for (int i = 0; i < fits.length; i++) for (int k = 0; k < held.size(); k++) {
            ItemStack stack = held.get(k);
            fits[i][k] = wanted.get(i).stream().anyMatch(want -> ItemStack.isSameItem(want, stack));
        }
        boolean[] without = Shares.unfilled(fits, held.stream().mapToInt(ItemStack::getCount).toArray());
        for (int i = 0; i < without.length; i++) if (without[i] && slots.get(i).highlight == 0) slots.get(i).highlight = RED;
    }

    private MissingAmounts() {}
}
