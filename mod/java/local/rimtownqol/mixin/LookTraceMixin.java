package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.function.Predicate;
import local.rimtownqol.LookTrace;
import local.rimtownqol.PerTick;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** It searches the entities along the whole view distance and only then drops the ones behind the block that is looked at. */
@Pseudo
@Mixin(targets = "com.atsuishio.superbwarfare.tools.TraceTool", remap = false)
abstract class LookTraceMixin {
    @WrapOperation(method = "cameraFindLookingEntity", remap = false, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;"))
    private static EntityHitResult rimtownqol$notBehindBlocks(Entity shooter, Vec3 from, Vec3 to, AABB box, Predicate<Entity> filter, double distance, Operation<EntityHitResult> original) {
        if (PerTick.on && (box = LookTrace.upToBlock(box, from, to, distance)) == null) return null;
        return original.call(shooter, from, to, box, filter, distance);
    }
}
