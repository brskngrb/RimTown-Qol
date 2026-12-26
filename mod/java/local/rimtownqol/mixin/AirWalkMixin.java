package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import it.hurts.sskirillss.relics.init.RelicsItems;
import it.hurts.sskirillss.relics.utils.RelicStacks;
import local.rimtownqol.Tweaks;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/** Relics goes through the whole inventory and all curios for every block an entity might collide with. */
@Pseudo
@Mixin(targets = "it.hurts.sskirillss.relics.items.relics.back.GlitchyMantleItem", remap = false)
abstract class AirWalkMixin {
    @Unique private static final Tweaks.Without rimtownqol$mantle = new Tweaks.Without();

    @Unique
    private static boolean rimtownqol$bare(LivingEntity entity) {
        return rimtownqol$mantle.test(entity, who -> !RelicStacks.lookup(who, (Item) RelicsItems.GLITCHY_MANTLE.get(), "glitch").located().isEmpty());
    }

    @WrapMethod(method = "canWalkOnAir", remap = false)
    private static boolean rimtownqol$walk(LivingEntity entity, Operation<Boolean> original) {
        return !rimtownqol$bare(entity) && original.call(entity);
    }

    @WrapMethod(method = "canPhase", remap = false)
    private static boolean rimtownqol$phase(LivingEntity entity, Operation<Boolean> original) {
        return !rimtownqol$bare(entity) && original.call(entity);
    }
}
