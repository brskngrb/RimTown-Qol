package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.block.entity.GunSmithTableBlockEntity;
import local.rimtownqol.TableBatch;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Marks the drawing of a workbench standing in the world. */
@Pseudo
@Mixin(targets = "com.tacz.guns.client.renderer.block.GunSmithTableRenderer", remap = false)
abstract class TableRendererMixin {
    @WrapMethod(method = "render(Lcom/tacz/guns/block/entity/GunSmithTableBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", remap = false)
    private void rimtownqol$mark(GunSmithTableBlockEntity table, float partial, PoseStack poses, MultiBufferSource buffer, int light, int overlay, Operation<Void> original) {
        boolean before = TableBatch.waits;
        TableBatch.waits = TableBatch.canWait(buffer);
        try { original.call(table, partial, poses, buffer, light, overlay); } finally { TableBatch.waits = before; }
    }
}
