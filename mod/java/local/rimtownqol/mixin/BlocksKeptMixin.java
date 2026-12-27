package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import java.util.ArrayList;
import java.util.List;
import local.rimtownqol.BlocksKept;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** RuOK: large models and Touhou Little Maid's blocks vanished as soon as 64 other block entities were nearer. */
@Pseudo
@Mixin(targets = "team.teampotato.ruok.util.entity.block.BlockEntityUtil", remap = false)
abstract class BlocksKeptMixin {
    @WrapOperation(method = "computeVisibleBlockEntities", remap = false,
            at = @At(value = "INVOKE", target = "Lteam/teampotato/ruok/util/entity/block/BlockCulling;isWhite(Lnet/minecraft/world/level/block/entity/BlockEntity;)Z"))
    private static boolean rimtownqol$uncounted(BlockEntity block, Operation<Boolean> original, @Share("kept") LocalRef<List<BlockEntity>> kept) {
        if (kept.get() == null) kept.set(new ArrayList<>());
        return BlocksKept.uncounted(block, original.call(block), kept.get());
    }

    @ModifyReturnValue(method = "computeVisibleBlockEntities", remap = false, at = @At("RETURN"))
    private static List<BlockEntity> rimtownqol$kept(List<BlockEntity> nearest, @Share("kept") LocalRef<List<BlockEntity>> kept) {
        return kept.get() == null ? nearest : BlocksKept.join(nearest, kept.get());
    }
}
