package local.rimtownqol.mixin;

import local.rimtownqol.ShapeQuery;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Client Tweaks looks at the player's hand for the shape of every block, and only then whether the player is asking. */
@Pseudo
@Mixin(targets = "net.blay09.mods.clienttweaks.tweak.ChainBuildingSupport", remap = false)
abstract class ChainShapeMixin {
    @Inject(method = "getShape", at = @At("HEAD"), cancellable = true, remap = false)
    private static void rimtownqol$notPlayer(BlockState state, BlockPos pos, CollisionContext context, VoxelShape shape, CallbackInfoReturnable<VoxelShape> cir) {
        if (!ShapeQuery.byPlayer(context)) cir.setReturnValue(null);
    }
}
