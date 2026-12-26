package local.rimtownqol;

import dev.tc4port.thaumcraft.api.aspect.AspectId;
import dev.tc4port.thaumcraft.api.aspect.BuiltinAspects;
import dev.tc4port.thaumcraft.api.wand.WandCapabilities;
import dev.tc4port.thaumcraft.api.wand.WandPartApi;
import dev.tc4port.thaumcraft.api.wand.WandRodSpec;
import dev.tc4port.thaumcraft.api.wand.WandTool;
import dev.tc4port.thaumcraft.aspect.AspectCatalog;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Tells what a wand rod holds and what a wand cap saves, which Thaumcraft only shows on the finished wand. */
public final class WandParts {
    static void start() {
        NeoForge.EVENT_BUS.addListener((ItemTooltipEvent e) -> {
            if (!Feature.WAND_PARTS.on() || Minecraft.getInstance().level == null) return; // the values come with the world
            List<Component> lines = lines(e.getItemStack());
            // a bracelet tells its capacity itself, right below its name
            if (!lines.isEmpty()) e.getToolTip().addAll(Math.min(bracelet(e.getItemStack()) ? 2 : 1, e.getToolTip().size()), lines);
        });
    }

    public static List<Component> lines(ItemStack stack) {
        List<Component> lines = new ArrayList<>();
        WandPartApi.rod(stack).ifPresent(rod -> {
            MutableComponent line = Component.translatable("item.capacity.text").append(" " + rod.capacity()).withStyle(ChatFormatting.GOLD);
            if (!rod.staff()) line.append(Component.translatable("rimtownqol.sceptre", WandPartApi.maximumCentivis(rod.materialId(), true) / 100).withStyle(ChatFormatting.GRAY));
            lines.add(line);
            effects(rod, lines);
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
        WandTool tool = bracelet(stack) ? stack.getCapability(WandCapabilities.TOOL) : null;
        if (tool != null) WandPartApi.rod(tool.specification().rod()).ifPresent(rod -> effects(rod, lines));
        return lines;
    }

    /** Thaumic Bases' bracelets are wands that cannot be taken apart, so their rod is never seen by itself. */
    private static boolean bracelet(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id.getNamespace().equals("thaumicbases") && id.getPath().endsWith("_casting_bracelet");
    }

    /** What a wand with this rod does by itself, which is otherwise only told in the Thaumonomicon. */
    private static void effects(WandRodSpec rod, List<Component> lines) {
        switch (rod.recharge().mode()) {
            case ASPECT -> rod.recharge().aspect().ifPresent(aspect -> effect(lines, "recharge", AspectCatalog.tooltipName(aspect)));
            case ANY -> effect(lines, "recharge_any");
            case NONE -> {}
        }
        // these are not in the rod's own data
        switch (rod.materialId().serialized()) {
            case "tainted_magic:warpwood", "tainted_magic:warpwood_staff" -> effect(lines, "warpwood");
            case "forbidden_magic:infernal" -> {
                effect(lines, "infernal", AspectCatalog.tooltipName(BuiltinAspects.IGNIS));
                effect(lines, "infernal_ward");
            }
            case "forbidden_magic:tainted" -> {
                effect(lines, "tainted");
                effect(lines, "tainted_feed");
            }
            case "forbidden_magic:profane" -> effect(lines, "profane");
            case "forbidden_magic:neutronium", "forbidden_magic:neutronium_staff" -> effect(lines, "neutronium");
            default -> {}
        }
        if (rod.runes()) effect(lines, "potency");
    }

    private static void effect(List<Component> lines, String key, Object... values) {
        lines.add(Component.translatable("rimtownqol.rod." + key, values).withStyle(ChatFormatting.AQUA));
    }

    /** Thaumcraft never lets vis costs fall below a tenth. */
    private static Component cost(float modifier) {
        int percent = Math.round((Math.max(modifier, 0.1F) - 1) * 100);
        return percent > 0 ? Component.translatable("tc.vis.cost").append(" +" + percent + "%").withStyle(ChatFormatting.RED)
                : Component.translatable("tc.visdiscount").append(" " + -percent + "%").withStyle(percent < 0 ? ChatFormatting.GREEN : ChatFormatting.GRAY);
    }

    private WandParts() {}
}
