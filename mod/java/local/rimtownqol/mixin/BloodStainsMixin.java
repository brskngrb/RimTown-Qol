package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectCollection;
import local.rimtownqol.NearStains;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "breenihilation.hemodynamics.client.world.BloodStainClient", remap = false)
abstract class BloodStainsMixin {
    @WrapOperation(method = "update", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/longs/Long2ObjectOpenHashMap;values()Lit/unimi/dsi/fastutil/objects/ObjectCollection;"), remap = false)
    private static ObjectCollection<Object> rimtownqol$near(Long2ObjectOpenHashMap<Object> stains, Operation<ObjectCollection<Object>> values,
                                                            @Local(argsOnly = true) Vec3 camera, @Local(ordinal = 1) double far) {
        return NearStains.of(stains, values.call(stains), camera, far);
    }
}
