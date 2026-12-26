package local.rimtownqol.mixin;

import java.util.function.Supplier;
import local.rimtownqol.GlowingCats;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Every glow of the cat mod is made here, which tells who can glow without looking through all entities. */
@Pseudo
@Mixin(targets = "cn.laowu.mod.CatVisualStates", remap = false)
abstract class GlowMarkMixin {
    @Inject(method = "getOrCreate", at = @At("HEAD"), remap = false)
    private void rimtownqol$mark(Entity entity, Supplier<?> factory, CallbackInfoReturnable<Object> cir) {
        GlowingCats.mark(entity);
    }
}
