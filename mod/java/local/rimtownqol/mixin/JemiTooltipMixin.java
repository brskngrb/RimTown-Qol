package local.rimtownqol.mixin;

import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.runtime.IJeiKeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Newer JEI has these methods, EMI's bridge does not: pointing at a slot of Thaumcraft's arcane crafting replaced the page by an error. */
@Pseudo
@Mixin(targets = "dev.emi.emi.jemi.impl.JemiTooltipBuilder", remap = false)
abstract class JemiTooltipMixin {
    @Shadow(remap = false) @Final private List<Component> legacyText;
    @Shadow(remap = false) public abstract void add(FormattedText text);

    /** A copy: EMI adds its own lines elsewhere, so there is nothing in here that a page would have to take out. */
    public List<Either<FormattedText, TooltipComponent>> getLines() {
        List<Either<FormattedText, TooltipComponent>> lines = new ArrayList<>();
        for (Component line : legacyText) lines.add(Either.left(line));
        return lines;
    }

    public void addKeyUsageComponent(String translationKey, IJeiKeyMapping key) { add(Component.translatable(translationKey, key.getTranslatedKeyMessage())); }

    public void clearIngredient() {}
}
