package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.HashMap;
import local.rimtownqol.SharedTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Mods are constructed at the same time. Create: New Age adds its sound to Create's table, and when Create is just going through that
 * table, the game does not start. New Age prepares its own sound, so Create may miss it.
 */
@Pseudo
@Mixin(targets = "com.simibubi.create.AllSoundEvents", remap = false)
abstract class CreateSoundsMixin {
    @ModifyExpressionValue(method = "<clinit>", at = @At(value = "NEW", target = "()Ljava/util/HashMap;", ordinal = 0, remap = false), remap = false, require = 0)
    private static HashMap<?, ?> rimtownqol$shared(HashMap<?, ?> table) { return new SharedTable<>(); }
}
