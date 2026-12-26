package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.rimtownqol.BorderBatch;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.anthonyhilyard.itemborders.ItemBorders", remap = false)
abstract class ItemBordersMixin {
    @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lcom/anthonyhilyard/iceberg/util/GuiHelper;drawGradientRect(Lorg/joml/Matrix4f;IIIIIII)V"), remap = false)
    private static void rimtownqol$collect(Matrix4f matrix, int z, int left, int top, int right, int bottom, int start, int end, Operation<Void> original) {
        if (!BorderBatch.add(matrix, z, left, top, right, bottom, start, end)) original.call(matrix, z, left, top, right, bottom, start, end);
    }
}
