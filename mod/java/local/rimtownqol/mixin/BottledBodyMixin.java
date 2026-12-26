package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import local.rimtownqol.BottledMimics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Players are drawn as translucent, like the bottle's glass, and whichever comes first hides the other: here the body always does. */
@Pseudo
@Mixin(targets = "firis.mobbottle.client.renderer.MobBottleBlockEntityRenderer", remap = false)
abstract class BottledBodyMixin {
    @WrapOperation(method = "render(Lfiris/mobbottle/common/blockentity/MobBottleBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;render(Lnet/minecraft/world/entity/Entity;DDDFFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"), remap = false)
    private void rimtownqol$first(EntityRenderDispatcher all, Entity body, double x, double y, double z, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light, Operation<Void> draw) {
        BottledMimics.draw(body, buffers, b -> draw.call(all, body, x, y, z, yaw, partial, pose, b, light));
    }
}
