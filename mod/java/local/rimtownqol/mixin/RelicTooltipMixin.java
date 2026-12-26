package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.List;
import local.rimtownqol.RelicText;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The same for the tooltips and lists of the relic screens, which the game splits. */
@Pseudo
@Mixin(targets = {
        "it.hurts.sskirillss.relics.client.screen.description.ability.widgets.AbilityCardWidget",
        "it.hurts.sskirillss.relics.client.screen.description.ability.widgets.AbilityExperienceContainerWidget",
        "it.hurts.sskirillss.relics.client.screen.description.ability.widgets.AbilityStatisticContainerWidget",
        "it.hurts.sskirillss.relics.client.screen.description.general.widgets.base.AbstractPlateWidget",
        "it.hurts.sskirillss.relics.client.screen.description.general.widgets.DiscordWidget",
        "it.hurts.sskirillss.relics.client.screen.description.general.widgets.DocumentationWidget",
        "it.hurts.sskirillss.relics.client.screen.description.general.widgets.OptionsWidget",
        "it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils",
        "it.hurts.sskirillss.relics.client.screen.description.relic.widgets.BigRelicCardWidget",
        "it.hurts.sskirillss.relics.client.screen.description.relic.widgets.BookmarkWidget",
        "it.hurts.sskirillss.relics.client.screen.description.relic.widgets.RelicExperienceWidget",
        "it.hurts.sskirillss.relics.client.screen.description.relic.widgets.RelicStatisticContainerWidget",
        "it.hurts.sskirillss.relics.client.screen.description.research.widgets.HintWidget",
        "it.hurts.sskirillss.relics.client.screen.description.synergy.widgets.SynergyCardWidget"
}, remap = false)
abstract class RelicTooltipMixin {
    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Font;split(Lnet/minecraft/network/chat/FormattedText;I)Ljava/util/List;"), remap = false)
    private static List<FormattedCharSequence> rimtownqol$split(Font font, FormattedText text, int width, Operation<List<FormattedCharSequence>> original) {
        List<FormattedCharSequence> lines = RelicText.split(font, text, width);
        return lines != null ? lines : original.call(font, text, width);
    }
}
