package local.rimtownqol;

import dev.tc4port.thaumcraft.api.aspect.AspectId;
import dev.tc4port.thaumcraft.api.wand.WandPartApi;
import dev.tc4port.thaumcraft.aspect.AspectCatalog;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Tells what a wand rod holds and what a wand cap saves, which Thaumcraft only shows on the finished wand. */
public final class WandParts {
    static void start() {
        NeoForge.EVENT_BUS.addListener((ItemTooltipEvent e) -> {
            if (!Feature.WAND_PARTS.on() || Minecraft.getInstance().level == null) return; // the values come with the world
            List<Component> lines = lines(e.getItemStack());
            if (!lines.isEmpty()) e.getToolTip().addAll(Math.min(1, e.getToolTip().size()), lines);
        });
    }

    public static List<Component> lines(ItemStack stack) {
        List<Component> lines = new ArrayList<>();
        WandPartApi.rod(stack).ifPresent(rod -> {
            MutableComponent line = Component.translatable("item.capacity.text").append(" " + rod.capacity()).withStyle(ChatFormatting.GOLD);
            if (!rod.staff()) line.append(Component.translatable("rimtownqol.sceptre", WandPartApi.maximumCentivis(rod.materialId(), true) / 100).withStyle(ChatFormatting.GRAY));
            lines.add(line);
        });
        WandPartApi.cap(stack).ifPresent(cap -> {
            lines.add(cost(cap.baseCostModifier()));
            if (cap.specialCostModifierAspects().isEmpty() || cap.specialCostModifier() == cap.baseCostModifier()) return;
            MutableComponent line = Component.literal(" ");
            boolean first = true;
            for (AspectId aspect : cap.specialCostModifierAspects().stream().sorted().toList()) {
                if (!first) line.append(Component.literal(" ").withStyle(ChatFormatting.GRAY));
                line.append(AspectCatalog.tooltipName(aspect));
                first = false;
            }
            lines.add(line.append(Component.literal(": ").withStyle(ChatFormatting.GRAY)).append(cost(cap.specialCostModifier())));
        });
        return lines;
    }

    /** Thaumcraft never lets vis costs fall below a tenth. */
    private static Component cost(float modifier) {
        int percent = Math.round((Math.max(modifier, 0.1F) - 1) * 100);
        return percent > 0 ? Component.translatable("tc.vis.cost").append(" +" + percent + "%").withStyle(ChatFormatting.RED)
                : Component.translatable("tc.visdiscount").append(" " + -percent + "%").withStyle(percent < 0 ? ChatFormatting.GREEN : ChatFormatting.GRAY);
    }

    private WandParts() {}
}
