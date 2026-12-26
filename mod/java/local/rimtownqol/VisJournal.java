package local.rimtownqol;

import dev.obscuria.loot_journal.client.renderer.PickupOverlay;
import dev.obscuria.loot_journal.config.ClientConfig;
import dev.tc4port.thaumcraft.api.aspect.AspectId;
import dev.tc4port.thaumcraft.api.vis.VisPaymentSlot;
import dev.tc4port.thaumcraft.api.vis.VisStorage;
import dev.tc4port.thaumcraft.api.vis.VisStorageCapabilities;
import dev.tc4port.thaumcraft.api.wand.WandCapabilities;
import dev.tc4port.thaumcraft.entity.AspectOrbEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * Shows vis that reaches the player's wands and amulets in Loot Journal. The server does not say why a wand got fuller,
 * so what the wands and amulets hold is compared every tick, and a wand only counts when an orb was taken or a node is tapped.
 */
final class VisJournal {
    private record Held(Item item, Map<AspectId, Integer> vis) {}
    private static final class Change { final AspectId aspect; final long tick; final boolean amulet, tapped; int amount;
        Change(AspectId aspect, int amount, long tick, boolean amulet, boolean tapped) { this.aspect = aspect; this.amount = amount; this.tick = tick; this.amulet = amulet; this.tapped = tapped; } }

    /** Ticks to wait for the packets that belong together, and how long an orb or an amulet's loss can explain a gain. */
    private static final int SETTLE = 4, EXPLAINS = 20;
    private static Map<String, Held> held = new HashMap<>();
    private static final List<Change> gains = new ArrayList<>(), orbs = new ArrayList<>(), given = new ArrayList<>();
    private static final Map<AspectId, Integer> rest = new HashMap<>(), total = new HashMap<>();
    private static LocalPlayer owner;

    static void start() {
        NeoForge.EVENT_BUS.addListener((EntityLeaveLevelEvent e) -> {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null && e.getLevel() == player.level() && e.getEntity() instanceof AspectOrbEntity orb && orb.distanceToSqr(player) < 16)
                orbs.add(new Change(orb.aspect(), orb.aspectValue() * 100, player.level().getGameTime(), false, false));
        });
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> tick(Minecraft.getInstance().player));
    }

    private static void tick(LocalPlayer player) {
        if (player != owner) { owner = player; held = new HashMap<>(); gains.clear(); orbs.clear(); given.clear(); rest.clear(); }
        if (player == null || !PlusConfig.VIS_JOURNAL.get()) { held.clear(); return; }
        long now = player.level().getGameTime();
        Map<String, Held> before = held;
        held = new HashMap<>();
        total.clear();
        int inHand = !player.isUsingItem() ? -1 : player.getUsedItemHand() == InteractionHand.OFF_HAND ? Inventory.SLOT_OFFHAND : player.getInventory().selected;
        for (int slot = 0; slot <= Inventory.SLOT_OFFHAND; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.isEmpty() && stack.getCapability(WandCapabilities.TOOL) != null) compare("wand" + slot, stack, before, now, false, slot == inHand);
        }
        CuriosApi.getCuriosInventory(player).ifPresent(worn -> worn.getCurios().forEach((name, slots) -> {
            for (int slot = 0; slot < slots.getStacks().getSlots(); slot++) {
                ItemStack stack = slots.getStacks().getStackInSlot(slot);
                if (!stack.isEmpty()) compare(name + slot, stack, before, now, true, false);
            }
        }));
        orbs.removeIf(o -> now - o.tick > EXPLAINS || o.amount <= 0);
        given.removeIf(g -> now - g.tick > EXPLAINS || g.amount <= 0);
        gains.removeIf(gain -> {
            if (now - gain.tick < SETTLE) return false;
            int counts = gain.amulet ? gain.amount : take(orbs, gain);
            if (gain.tapped) { take(given, gain); counts += gain.amount; }
            if (counts > 0) show(player, gain.aspect, counts);
            return true;
        });
    }

    private static void compare(String where, ItemStack stack, Map<String, Held> before, long now, boolean amulet, boolean tapped) {
        VisStorage storage = stack.getCapability(VisStorageCapabilities.ITEM);
        if (storage == null || amulet && !storage.supportsPayment(VisPaymentSlot.ACCESSORY)) return;
        Map<AspectId, Integer> vis = storage.snapshot().currentCentivis();
        vis.forEach((aspect, amount) -> total.merge(aspect, amount, Integer::sum));
        held.put(where, new Held(stack.getItem(), vis));
        Held old = before.get(where);
        if (old == null || old.item != stack.getItem() || old.vis.equals(vis)) return;
        for (AspectId aspect : vis.keySet()) {
            int more = vis.get(aspect) - old.vis.getOrDefault(aspect, 0);
            if (more > 0) gains.add(new Change(aspect, more, now, amulet, tapped));
        }
        if (amulet) old.vis.forEach((aspect, amount) -> { int less = amount - vis.getOrDefault(aspect, 0); if (less > 0) given.add(new Change(aspect, less, now, true, false)); });
    }

    /** Takes as much of the gain as the causes account for. */
    private static int take(List<Change> causes, Change gain) {
        int taken = 0;
        for (Change cause : causes) if (cause.aspect.equals(gain.aspect) && gain.amount > 0) {
            int part = Math.min(cause.amount, gain.amount);
            cause.amount -= part; gain.amount -= part; taken += part;
        }
        return taken;
    }

    /** The journal counts in whole vis, so fractions wait until they add up. */
    private static void show(LocalPlayer player, AspectId aspect, int centivis) {
        int sum = rest.getOrDefault(aspect, 0) + centivis;
        rest.put(aspect, sum % 100);
        if (sum >= 100 && ClientConfig.INSTANCE.getENABLE_LOOT_JOURNAL().get()) PickupOverlay.INSTANCE.add(new VisPickupEvent(player, aspect, sum / 100));
    }

    static int total(AspectId aspect) { return total.getOrDefault(aspect, 0) / 100; }

    private VisJournal() {}
}
