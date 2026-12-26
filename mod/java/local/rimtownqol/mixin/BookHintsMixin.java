package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.tc4port.thaumcraft.common.TCClientConfig;
import dev.tc4port.thaumcraft.data.PlayerKnowledgeData;
import dev.tc4port.thaumcraft.research.ResearchEntryDefinition;
import java.util.List;
import local.rimtownqol.BookHints;
import local.rimtownqol.Feature;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Below "Missing required research!", says which. */
@Pseudo
@Mixin(targets = "dev.tc4port.thaumcraft.client.ResearchBrowserScreen", remap = false)
abstract class BookHintsMixin {
    @Shadow(remap = false) private PlayerKnowledgeData knowledge() { throw new AssertionError(); }

    @Inject(method = "renderResearchTooltip", at = @At(value = "INVOKE", target = "Ldev/tc4port/thaumcraft/research/ResearchEntryDefinition;warp()I", ordinal = 0, remap = false), remap = false)
    private void rimtownqol$needs(GuiGraphics graphics, ResearchEntryDefinition research, int mouseX, int mouseY, CallbackInfo info, @Local List<Component> lines) {
        if (!Feature.RESEARCH_HINTS.on()) return;
        PlayerKnowledgeData knowledge = this.knowledge();
        if (knowledge.hasCompletedResearch(research.key()) || research.requirementsMet(knowledge)) return;
        lines.addAll(BookHints.lines(research, knowledge, TCClientConfig.obscureLockedResearchNames()));
    }
}
