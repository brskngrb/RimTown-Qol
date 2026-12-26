package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import local.rimtownqol.Tweaks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Millenaire asks the disk every tick for a file only its developers use. While it is absent, once a second will do. */
@Pseudo
@Mixin(targets = "org.millenaire.catalog.client.CatalogClientEvents", remap = false)
abstract class CatalogJobMixin {
    @Unique private static int rimtownqol$wait;

    @WrapOperation(method = "onClientTick", at = @At(value = "INVOKE", target = "Ljava/nio/file/Files;exists(Ljava/nio/file/Path;[Ljava/nio/file/LinkOption;)Z"), remap = false)
    private static boolean rimtownqol$seldom(Path file, LinkOption[] options, Operation<Boolean> original) {
        if (Tweaks.ON && rimtownqol$wait > 0) { rimtownqol$wait--; return false; }
        boolean there = original.call(file, options);
        if (!there) rimtownqol$wait = 19;
        return there;
    }
}
