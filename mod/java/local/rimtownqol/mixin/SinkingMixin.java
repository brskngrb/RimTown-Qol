package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.rimtownqol.Tweaks;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Artifacts searches all equipment for something that makes a player sink each time it is asked whether they swim, many times a tick. */
@Pseudo
@Mixin(targets = "artifacts.event.ArtifactHooks", remap = false)
abstract class SinkingMixin {
    @Unique private static final Tweaks.Without rimtownqol$sinking = new Tweaks.Without();

    @WrapOperation(method = "onPlayerSwim", remap = false, at = @At(value = "INVOKE", target = "Lartifacts/equipment/EquipmentHelper;hasAbilityActive(Lnet/minecraft/core/component/DataComponentType;Lnet/minecraft/world/entity/LivingEntity;Z)Z"))
    private static boolean rimtownqol$notAgain(DataComponentType<?> ability, LivingEntity player, boolean skipCooling, Operation<Boolean> original) {
        return !rimtownqol$sinking.test(player, who -> original.call(ability, who, skipCooling)) && original.call(ability, player, skipCooling);
    }
}
