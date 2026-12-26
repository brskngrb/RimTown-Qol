package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * For every entity the radar looks up both teams to see whether it is invisible to the player. Teams only matter for one
 * that is invisible at all. Players are left alone: Chromeware has some that are hidden without being invisible.
 */
@Pseudo
@Mixin(targets = "xaero.hud.minimap.radar.state.RadarStateUpdater", remap = false)
abstract class RadarInvisibleMixin {
    @WrapOperation(method = "isInvisibleTo", remap = false, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isInvisibleTo(Lnet/minecraft/world/entity/player/Player;)Z"))
    private boolean rimtownqol$visibleAnyway(Entity entity, Player player, Operation<Boolean> original) {
        return (entity instanceof Player || entity.isInvisible()) && original.call(entity, player);
    }
}
