package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.GlStateManager;
import java.nio.ByteBuffer;
import local.rimtownqol.Tweaks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Xaero's World Map maps an upload buffer for every change to a map tile, which makes the game wait for the graphics
 * driver. Let it write into plain memory instead, and hand that to the driver in one go. Render thread only.
 */
@Pseudo
@Mixin(targets = "xaero.map.region.texture.RegionTexture", remap = false)
abstract class MapUploadMixin {
    @Unique private static final int UNPACK = 0x88EC, WRITE_ONLY = 0x88B9, STREAM_DRAW = 0x88E0;
    /** As long as RegionTexture.PBO_UNPACK_LENGTH. */
    @Unique private static final ByteBuffer rimtownqol$memory = ByteBuffer.allocateDirect(16384);
    @Unique private static boolean rimtownqol$filling;

    @WrapOperation(method = "writeToUnpackPBO(ILxaero/map/pool/buffer/PoolTextureDirectBufferUnit;Z)V", at = @At(value = "INVOKE", target = "Lxaero/map/graphics/PixelBuffers;glMapBuffer(II)Ljava/nio/ByteBuffer;"), remap = false)
    private ByteBuffer rimtownqol$fill(int target, int access, Operation<ByteBuffer> original) {
        if (!Tweaks.ON || target != UNPACK || access != WRITE_ONLY) return original.call(target, access);
        rimtownqol$filling = true;
        return rimtownqol$memory.clear();
    }

    @WrapOperation(method = "writeToUnpackPBO(ILxaero/map/pool/buffer/PoolTextureDirectBufferUnit;Z)V", at = @At(value = "INVOKE", target = "Lxaero/map/graphics/PixelBuffers;glUnmapBuffer(I)Z"), remap = false)
    private boolean rimtownqol$send(int target, Operation<Boolean> original) {
        if (!rimtownqol$filling) return original.call(target);
        rimtownqol$filling = false;
        GlStateManager._glBufferData(target, rimtownqol$memory.clear(), STREAM_DRAW);
        return true;
    }
}
