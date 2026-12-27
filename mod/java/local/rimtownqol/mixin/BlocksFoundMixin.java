package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.List;
import local.rimtownqol.BlocksKept;
import local.rimtownqol.PerTick;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** RuOK copies the list of all block entities for every frame, though it only uses it once per tick and most of them are never drawn. */
@Pseudo
@Mixin(targets = "team.teampotato.ruok.util.entity.block.WorldChunkUtil", remap = false)
abstract class BlocksFoundMixin {
    @Unique private static long rimtownqol$when = Long.MIN_VALUE;

    @WrapMethod(method = "refWorldChunk", remap = false)
    private static void rimtownqol$oncePerTick(Operation<Void> original) {
        long now = PerTick.now();
        if (PerTick.on && now == rimtownqol$when) return;
        rimtownqol$when = now;
        original.call();
    }

    @ModifyReturnValue(method = "getBlockEntities", remap = false, at = @At("RETURN"))
    private static List<BlockEntity> rimtownqol$drawable(List<BlockEntity> all) { return BlocksKept.drawable(all); }
}
