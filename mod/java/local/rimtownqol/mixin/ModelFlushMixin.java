package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.rimtownqol.TableBatch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** After every model TaCZ draws all that the whole game has collected so far, which a workbench does not need. */
@Pseudo
@Mixin(targets = "com.tacz.guns.client.model.bedrock.BedrockModel", remap = false)
abstract class ModelFlushMixin {
    @WrapOperation(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemDisplayContext;Lnet/minecraft/client/renderer/RenderType;IIFFFFLnet/minecraft/client/renderer/MultiBufferSource;)V", remap = false,
            at = @At(value = "INVOKE", ordinal = 0, target = "Lcom/tacz/guns/compat/iris/IrisCompat;endBatch(Lnet/minecraft/client/renderer/MultiBufferSource;)Z"))
    private boolean rimtownqol$later(MultiBufferSource buffer, Operation<Boolean> original) {
        if (!TableBatch.waits || buffer != Minecraft.getInstance().renderBuffers().bufferSource()) return original.call(buffer);
        TableBatch.waited++;
        return true;
    }
}
