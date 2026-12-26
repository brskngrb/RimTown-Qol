package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.HashMap;
import java.util.Map;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Time Vortex cleans the names of its few textures with a regular expression each time it draws with one. */
@Pseudo
@Mixin(targets = "com.plaaasma.timevortex.client.vortex.VortexRenderTypes", remap = false)
abstract class VortexNameMixin {
    @Unique private static final Map<String, String> rimtownqol$names = new HashMap<>();

    @WrapOperation(method = {"type", "backing"}, remap = false, at = @At(value = "INVOKE", target = "Ljava/lang/String;replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"))
    private static String rimtownqol$cleanOnce(String path, String unwanted, String with, Operation<String> original) {
        String known = rimtownqol$names.get(path);
        if (known == null) rimtownqol$names.put(path, known = original.call(path, unwanted, with));
        return known;
    }
}
