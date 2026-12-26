package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.rimtownqol.GlowingCats;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** With a single glowing cat around, the cat mod still looks through all entities in every frame. */
@Pseudo
@Mixin(targets = "cn.laowu.mod.client.CatPerformanceOutline", remap = false)
abstract class GlowSearchMixin {
    @WrapOperation(method = "indicators", remap = false, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;entitiesForRendering()Ljava/lang/Iterable;"))
    private static Iterable<Entity> rimtownqol$onlyMarked(ClientLevel level, Operation<Iterable<Entity>> original) {
        Iterable<Entity> marked = GlowingCats.in(level);
        return marked != null ? marked : original.call(level);
    }
}
