package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.rimtownqol.LookTrace;
import local.rimtownqol.PerTick;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Having found nothing it searches a second time: up close with the very same distance, far away also when a block already ended the view. */
@Pseudo
@Mixin(targets = "com.atsuishio.superbwarfare.client.overlay.OverlayTraceHandler", remap = false)
abstract class LookTwiceMixin {
    @WrapOperation(method = "handlePlayerTrace", remap = false, at = @At(value = "INVOKE", ordinal = 1, target = "Lcom/atsuishio/superbwarfare/tools/TraceTool;findLookingEntity(Lnet/minecraft/world/entity/Entity;D)Lnet/minecraft/world/entity/Entity;"))
    private static Entity rimtownqol$sameSearch(Entity player, double reach, Operation<Entity> original) {
        return PerTick.on ? null : original.call(player, reach);
    }

    @WrapOperation(method = "handleCameraTrace", remap = false, at = @At(value = "INVOKE", ordinal = 1, target = "Lcom/atsuishio/superbwarfare/tools/TraceTool;cameraFindLookingEntity(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;D)Lnet/minecraft/world/entity/Entity;"))
    private static Entity rimtownqol$sameBlock(Player player, Vec3 from, Vec3 view, double reach, Operation<Entity> original) {
        return PerTick.on && LookTrace.blocked ? null : original.call(player, from, view, reach);
    }
}
