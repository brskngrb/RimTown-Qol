package local.rimtownqol;

import dev.tc4port.thaumcraft.block.entity.DeconstructionTableBlockEntity;
import dev.tc4port.thaumcraft.client.DeconstructionTableScreen;
import dev.tc4port.thaumcraft.menu.DeconstructionTableMenu;
import dev.tc4port.thaumcraft.registry.TCSounds;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Takes finished aspects out of deconstruction tables within reach. It does what a player does by hand (open the table,
 * press the aspect, close it), so the server needs nothing; only the screen is never shown.
 */
final class AutoClaim {
    private static final int ANSWER = 100;
    /** Per table: when it may be tried again, and how long to wait after the next failure. */
    private static final Map<BlockPos, long[]> LATER = new HashMap<>();
    private static Object level;
    private static BlockPos asked;
    private static long askedAt;
    private static long now;

    static void start() {
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> tick());
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, AutoClaim::opening);
    }

    private static void tick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (mc.level != level) { level = mc.level; asked = null; LATER.clear(); }
        if (player == null || mc.level == null || mc.isPaused()) return;
        now++;
        if (asked != null) {
            if (now - askedAt < ANSWER && ready(mc, asked) != null) return;
            if (ready(mc, asked) == null) LATER.remove(asked);
            asked = null;
        }
        if (now % 5 != 0 || !PlusConfig.AUTO_CLAIM.get() || !idle(mc, player)) return;
        BlockPos table = nearest(mc, player);
        if (table == null) return;
        long[] wait = LATER.computeIfAbsent(table, t -> new long[]{0, 100});
        wait[0] = now + ANSWER + wait[1];
        wait[1] = Math.min(wait[1] * 2, 1200);
        asked = table; askedAt = now;
        mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(table).add(0, .5, 0), Direction.UP, table, false));
    }

    private static boolean idle(Minecraft mc, LocalPlayer player) {
        return mc.screen == null && mc.getOverlay() == null && player.isAlive() && !player.isSpectator() && !player.isShiftKeyDown()
            && !player.isUsingItem() && !player.isHandsBusy() && player.containerMenu == player.inventoryMenu
            && !mc.gameMode.isDestroying() && !mc.options.keyUse.isDown() && !mc.options.keyAttack.isDown();
    }

    private static DeconstructionTableBlockEntity ready(Minecraft mc, BlockPos pos) {
        return mc.level.isLoaded(pos) && mc.level.getBlockEntity(pos) instanceof DeconstructionTableBlockEntity table && table.aspect() != null ? table : null;
    }

    private static BlockPos nearest(Minecraft mc, LocalPlayer player) {
        int reach = (int) Math.ceil(player.blockInteractionRange()) + 1;
        BlockPos at = player.blockPosition(), best = null;
        double closest = Double.MAX_VALUE;
        for (int x = SectionPos.blockToSectionCoord(at.getX() - reach); x <= SectionPos.blockToSectionCoord(at.getX() + reach); x++)
            for (int z = SectionPos.blockToSectionCoord(at.getZ() - reach); z <= SectionPos.blockToSectionCoord(at.getZ() + reach); z++) {
                if (!mc.level.hasChunk(x, z)) continue;
                for (var entity : mc.level.getChunk(x, z).getBlockEntities().values()) {
                    if (!(entity instanceof DeconstructionTableBlockEntity table) || table.aspect() == null || !player.canInteractWithBlock(table.getBlockPos(), 0)) continue;
                    long[] wait = LATER.get(table.getBlockPos());
                    if (wait != null && now < wait[0]) continue;
                    double distance = player.distanceToSqr(Vec3.atCenterOf(table.getBlockPos()));
                    if (distance < closest && !othersCloser(mc, player, table.getBlockPos(), distance)) { closest = distance; best = table.getBlockPos(); }
                }
            }
        return best;
    }

    /** Whoever stands closer to a table is taken to be the one using it. */
    private static boolean othersCloser(Minecraft mc, LocalPlayer player, BlockPos table, double distance) {
        for (Player other : mc.level.players()) if (other != player && !other.isSpectator() && other.distanceToSqr(Vec3.atCenterOf(table)) < distance) return true;
        return false;
    }

    private static void opening(ScreenEvent.Opening event) {
        if (asked == null || !(event.getNewScreen() instanceof DeconstructionTableScreen screen)) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        DeconstructionTableMenu menu = screen.getMenu();
        if (player == null || player.containerMenu != menu) return;
        event.setCanceled(true);
        if (menu.aspect() != null) {
            mc.gameMode.handleInventoryButtonClick(menu.containerId, DeconstructionTableMenu.CLAIM_ASPECT_BUTTON);
            player.playSound(TCSounds.HHOFF.get(), .2F, 1 + player.getRandom().nextFloat() * .1F);
        }
        player.connection.send(new ServerboundContainerClosePacket(menu.containerId));
        menu.removed(player);
        player.containerMenu = player.inventoryMenu;
    }

    private AutoClaim() {}
}
