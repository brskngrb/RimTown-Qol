package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import local.rimtownqol.PerTick;
import net.neoforged.fml.loading.FMLLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/** The cat mod goes through the whole mod list, several times per cat and frame, to see whether Create is there. */
@Pseudo
@Mixin(targets = "cn.laowu.mod.compat.create.CreateIntegration", remap = false)
abstract class CreateLoadedMixin {
    @Unique private static Boolean rimtownqol$loaded;

    @WrapMethod(method = "isLoaded", remap = false)
    private static boolean rimtownqol$once(Operation<Boolean> original) {
        if (PerTick.on && rimtownqol$loaded != null) return rimtownqol$loaded;
        boolean loaded = original.call();
        if (FMLLoader.getLoadingModList() != null) rimtownqol$loaded = loaded;
        return loaded;
    }
}
