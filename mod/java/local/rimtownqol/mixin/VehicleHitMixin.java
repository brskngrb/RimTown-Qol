package local.rimtownqol.mixin;

import net.minecraft.world.entity.projectile.ProjectileUtil;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Empty: it only has the class pass through SwitchedOff.postApply once SuperbWarfare's own mixin is in it, for
 * VehicleSearchPatch. Mixins cannot select a method that another mixin added without knowing its full, generated name.
 */
@Mixin(value = ProjectileUtil.class, priority = 1500)
abstract class VehicleHitMixin {}
