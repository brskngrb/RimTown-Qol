package local.rimtownqol;

import com.mojang.logging.LogUtils;
import dev.tc4port.thaumcraft.api.aspect.AspectContainerView;
import dev.tc4port.thaumcraft.api.aspect.AspectId;
import dev.tc4port.thaumcraft.api.essentia.EssentiaApi;
import dev.tc4port.thaumcraft.api.research.ResearchRequirement;
import dev.tc4port.thaumcraft.api.research.ResearchApi;
import dev.tc4port.thaumcraft.aspect.AspectCatalog;
import dev.tc4port.thaumcraft.block.InfusionPillarBlock;
import dev.tc4port.thaumcraft.block.InfusionPillarTopBlock;
import dev.tc4port.thaumcraft.block.entity.ArcanePedestalBlockEntity;
import dev.tc4port.thaumcraft.block.entity.EssentiaMirrorBlockEntity;
import dev.tc4port.thaumcraft.block.entity.InfusionMatrixBlockEntity;
import dev.tc4port.thaumcraft.client.AspectGuiRender;
import dev.tc4port.thaumcraft.common.TCGameplayParameters;
import dev.tc4port.thaumcraft.item.WandItem;
import dev.tc4port.thaumcraft.recipe.InfusionEnchantmentRecipe;
import dev.tc4port.thaumcraft.recipe.InfusionRecipe;
import dev.tc4port.thaumcraft.api.recipe.InfusionRecipeInput;
import dev.tc4port.thaumcraft.recipe.InfusionRecipeOrdering;
import dev.tc4port.thaumcraft.registry.TCRecipes;
import dev.tc4port.thaumcraft.api.ThaumcraftTags;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/**
 * With a wand in hand and an infusion altar in sight: whether the essentia around it is enough for what lies on its
 * pedestals. Everything it reads is on the client already; only what is behind an essentia mirror is not.
 */
public final class InfusionCheck {
    private static final int LINE = 11, CELL = 18, PER_ROW = 8, PEDESTALS = 8, REFRESH = 10;

    private enum State { NONE, EMPTY, UNKNOWN, RESEARCH, READY, CRAFTING }
    private record Wish(State state, ItemStack output, Map<AspectId, Integer> need) {
        static Wish of(State state) { return new Wish(state, ItemStack.EMPTY, Map.of()); }
    }
    private record Report(Wish wish, List<InfusionStock.Row<AspectId>> rows, Map<AspectId, Integer> others, long total, int range, boolean mirrors) {}

    private static BlockPos at;
    private static ClientLevel in;
    private static long next;
    private static Report shown;

    static void start(IEventBus bus) {
        bus.addListener((RegisterGuiLayersEvent e) -> e.registerAboveAll(ResourceLocation.fromNamespaceAndPath(RimTownQoL.ID, "infusion_check"), InfusionCheck::render));
    }

    private static void render(GuiGraphics graphics, DeltaTracker time) {
        Minecraft mc = Minecraft.getInstance();
        if (!Feature.INFUSION_CHECK.on() || mc.options.hideGui || mc.player == null || mc.level == null || mc.player.isSpectator()
            || mc.screen != null && !(mc.screen instanceof ChatScreen) || !holdsWand(mc.player)) { forget(); return; }
        InfusionMatrixBlockEntity matrix = aimed(mc);
        if (matrix == null) { forget(); return; }
        long now = mc.level.getGameTime();
        if (shown == null || in != mc.level || !matrix.getBlockPos().equals(at) || now >= next || now < next - REFRESH) {
            in = mc.level;
            at = matrix.getBlockPos();
            next = now + REFRESH;
            shown = report(mc.level, mc.player, matrix);
        }
        draw(graphics, mc.font, shown);
    }

    private static void forget() { shown = null; in = null; }

    private static boolean holdsWand(Player player) {
        return player.getMainHandItem().getItem() instanceof WandItem || player.getOffhandItem().getItem() instanceof WandItem;
    }

    /** The matrix itself, or that of the pillar or the central pedestal looked at. */
    private static InfusionMatrixBlockEntity aimed(Minecraft mc) {
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return null;
        BlockPos pos = hit.getBlockPos();
        if (mc.level.getBlockEntity(pos) instanceof InfusionMatrixBlockEntity matrix) return matrix;
        var state = mc.level.getBlockState(pos);
        if (state.is(ThaumcraftTags.INFUSION_PEDESTALS)) return mc.level.getBlockEntity(pos.above(2)) instanceof InfusionMatrixBlockEntity matrix ? matrix : null;
        int up = state.getBlock() instanceof InfusionPillarBlock ? 2 : state.getBlock() instanceof InfusionPillarTopBlock ? 1 : 0;
        if (up == 0) return null;
        for (int x = -1; x <= 1; x += 2) for (int z = -1; z <= 1; z += 2)
            if (mc.level.getBlockEntity(pos.offset(x, up, z)) instanceof InfusionMatrixBlockEntity matrix) return matrix;
        return null;
    }

    private static Report report(ClientLevel level, Player player, InfusionMatrixBlockEntity matrix) {
        BlockPos origin = matrix.getBlockPos();
        int range = TCGameplayParameters.MACHINES_INFUSION_ESSENTIA_SEARCH_RANGE.intValue();
        Map<AspectId, Integer> have = new HashMap<>();
        boolean mirrors = false;
        // The same box as the matrix itself searches: one block less upwards.
        for (BlockEntity owner : owners(level, origin.offset(-range, -range, -range), origin.offset(range, range - 1, range))) {
            if (owner == matrix || EssentiaApi.source(level, owner.getBlockPos()) == null) continue;
            if (owner instanceof EssentiaMirrorBlockEntity mirror) mirrors |= mirror.linked();
            else if (owner instanceof AspectContainerView view) view.visibleAspects().amounts().forEach((aspect, amount) -> { if (amount > 0) have.merge(aspect, amount, Integer::sum); });
        }
        Wish wish;
        try {
            wish = wish(level, player, matrix);
        } catch (RuntimeException e) {
            LogUtils.getLogger().debug("Could not work out the infusion at {}", origin, e);
            wish = Wish.of(State.UNKNOWN);
        }
        return new Report(wish, InfusionStock.rows(wish.need(), have), InfusionStock.others(wish.need(), have), InfusionStock.total(have), range, mirrors);
    }

    private static List<BlockEntity> owners(ClientLevel level, BlockPos from, BlockPos to) {
        List<BlockEntity> owners = new ArrayList<>();
        for (int x = from.getX() >> 4; x <= to.getX() >> 4; x++) for (int z = from.getZ() >> 4; z <= to.getZ() >> 4; z++) {
            LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
            if (chunk == null) continue;
            for (BlockEntity owner : chunk.getBlockEntities().values()) {
                BlockPos p = owner.getBlockPos();
                if (!owner.isRemoved() && p.getX() >= from.getX() && p.getX() <= to.getX() && p.getY() >= from.getY() && p.getY() <= to.getY()
                    && p.getZ() >= from.getZ() && p.getZ() <= to.getZ()) owners.add(owner);
            }
        }
        return owners;
    }

    /** What the matrix would begin, or still needs, found the way it does itself. */
    private static Wish wish(ClientLevel level, Player player, InfusionMatrixBlockEntity matrix) {
        if (matrix.crafting()) return new Wish(State.CRAFTING, ItemStack.EMPTY, matrix.remainingEssentia());
        BlockPos origin = matrix.getBlockPos();
        ItemStack central = onPedestal(level, origin.below(2));
        if (central == null || central.isEmpty()) return Wish.of(State.EMPTY);
        // Of pedestals above one another only the highest counts.
        Map<Long, BlockPos> columns = new LinkedHashMap<>();
        for (BlockEntity owner : owners(level, origin.offset(-PEDESTALS, -10, -PEDESTALS), origin.offset(PEDESTALS, -1, PEDESTALS))) {
            BlockPos p = owner.getBlockPos();
            if (p.getX() == origin.getX() && p.getZ() == origin.getZ() || onPedestal(level, p) == null) continue;
            columns.merge(BlockPos.asLong(p.getX(), 0, p.getZ()), p, (a, b) -> a.getY() > b.getY() ? a : b);
        }
        List<ItemStack> components = columns.values().stream().map(p -> onPedestal(level, p)).filter(s -> s != null && !s.isEmpty()).toList();
        if (components.isEmpty()) return Wish.of(State.UNKNOWN);

        InfusionRecipeInput input = new InfusionRecipeInput(central, components);
        boolean locked = false;
        for (RecipeHolder<InfusionRecipe> holder : InfusionRecipeOrdering.forSelection(level.getRecipeManager().getAllRecipesFor(TCRecipes.INFUSION.get()))) {
            var match = holder.value().match(input, level.registryAccess()).orElse(null);
            if (match == null) continue;
            if (!knows(player, holder.value().research())) { locked = true; continue; }
            ItemStack output;
            try {
                output = holder.value().assembleBound(central, level.registryAccess(), match.binding());
            } catch (RuntimeException e) {
                output = holder.value().result();
            }
            return new Wish(State.READY, output, holder.value().aspects(central, match.binding()));
        }
        for (RecipeHolder<InfusionEnchantmentRecipe> holder : level.getRecipeManager().getAllRecipesFor(TCRecipes.INFUSION_ENCHANTMENT.get())) {
            if (!holder.value().matches(input, level)) continue;
            if (!knows(player, holder.value().research())) { locked = true; continue; }
            var result = holder.value().resolve(central).orElse(null);
            if (result != null) return new Wish(State.READY, result.output(), result.cost().aspects().amounts());
        }
        return Wish.of(locked ? State.RESEARCH : State.UNKNOWN);
    }

    private static boolean knows(Player player, ResearchRequirement research) {
        return research.key().map(key -> ResearchApi.isComplete(player, key)).orElse(true);
    }

    /** Null where there is no pedestal. */
    private static ItemStack onPedestal(ClientLevel level, BlockPos pos) {
        if (!level.getBlockState(pos).is(ThaumcraftTags.INFUSION_PEDESTALS)) return null;
        if (level.getBlockEntity(pos) instanceof ArcanePedestalBlockEntity pedestal) return pedestal.item().copy();
        var items = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, null);
        return items == null || items.getSlots() == 0 ? null : items.getStackInSlot(0).copy();
    }

    private static Component text(String key, ChatFormatting color, Object... with) {
        return Component.translatable("rimtownqol.altar." + key, with).withStyle(color);
    }

    private static void draw(GuiGraphics graphics, Font font, Report r) {
        List<Component> head = new ArrayList<>(), foot = new ArrayList<>();
        int missing = InfusionStock.missing(r.rows());
        ItemStack output = r.wish().output();
        switch (r.wish().state()) {
            case EMPTY -> head.add(text("empty", ChatFormatting.GRAY));
            case UNKNOWN -> head.add(text("no_recipe", ChatFormatting.YELLOW));
            case RESEARCH -> head.add(text("research", ChatFormatting.YELLOW));
            case CRAFTING -> head.add(text("crafting", ChatFormatting.LIGHT_PURPLE));
            default -> { if (!output.isEmpty()) head.add(output.getHoverName()); }
        }
        if (r.wish().state() == State.READY || r.wish().state() == State.CRAFTING)
            head.add(r.rows().isEmpty() ? text("done", ChatFormatting.GREEN) : missing == 0 ? text("enough", ChatFormatting.GREEN) : text("short", ChatFormatting.RED, missing));
        foot.add(text("total", ChatFormatting.GRAY, r.range(), Component.literal(Long.toString(r.total())).withStyle(ChatFormatting.WHITE)));
        if (r.mirrors()) foot.add(text("mirror", ChatFormatting.DARK_AQUA));

        boolean icon = r.wish().state() == State.READY && !output.isEmpty();
        int names = 0, numbers = 0, width = 0;
        List<Component> name = new ArrayList<>(), number = new ArrayList<>();
        for (var row : r.rows()) {
            Component n = AspectCatalog.tooltipName(row.aspect());
            boolean ok = row.missing() == 0;
            Component c = Component.literal(row.have() + " / " + row.need()).withStyle(ok ? ChatFormatting.GREEN : ChatFormatting.RED);
            name.add(n);
            number.add(ok ? c : Component.empty().append(c).append(" ").append(text("missing", ChatFormatting.GRAY, row.missing())));
            names = Math.max(names, font.width(n));
            numbers = Math.max(numbers, font.width(number.getLast()));
        }
        if (!r.rows().isEmpty()) width = 13 + names + 8 + numbers;
        for (int i = 0; i < head.size(); i++) width = Math.max(width, font.width(head.get(i)) + (icon ? 20 : 0));
        for (Component line : foot) width = Math.max(width, font.width(line));
        width = Math.max(width, Math.min(PER_ROW, r.others().size()) * CELL);
        int grid = (r.others().size() + PER_ROW - 1) / PER_ROW * CELL;
        int height = head.size() * LINE + r.rows().size() * LINE + foot.size() * LINE + grid + 4;

        // Beside the crosshair and no higher, as Jade's box may reach down to it.
        int x = Math.max(4, Math.min(graphics.guiWidth() / 2 + 14, graphics.guiWidth() - width - 6));
        int y = Math.max(4, Math.min(graphics.guiHeight() / 2 - 8, graphics.guiHeight() - height - 44));
        graphics.fill(x - 4, y - 4, x + width + 4, y + height, 0xD0101014);
        graphics.renderOutline(x - 4, y - 4, width + 8, height + 4, 0x80A060D0);
        if (icon) graphics.renderItem(output, x, y + (head.size() * LINE - 18) / 2);
        for (Component line : head) { graphics.drawString(font, line, x + (icon ? 20 : 0), y, -1); y += LINE; }
        y += 1;
        for (int i = 0; i < r.rows().size(); i++, y += LINE) {
            AspectGuiRender.blitScaled(graphics, r.rows().get(i).aspect(), x, y - 1, .625F, 1);
            graphics.drawString(font, name.get(i), x + 13, y, -1);
            graphics.drawString(font, number.get(i), x + width - font.width(number.get(i)), y, -1);
        }
        for (Component line : foot) { graphics.drawString(font, line, x, y, -1); y += LINE; }
        int i = 0;
        for (var other : r.others().entrySet()) {
            int left = x + i % PER_ROW * CELL, top = y + i / PER_ROW * CELL;
            AspectGuiRender.blit(graphics, other.getKey(), left, top, 1);
            String amount = other.getValue().toString();
            graphics.pose().pushPose();
            graphics.pose().translate(left + 17, top + 17, 200);
            graphics.pose().scale(.625F, .625F, 1);
            graphics.drawString(font, amount, -font.width(amount), -8, -1);
            graphics.pose().popPose();
            i++;
        }
    }

    private InfusionCheck() {}
}
