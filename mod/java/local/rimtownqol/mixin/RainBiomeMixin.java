package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.rimtownqol.Tweaks;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Particle Rain asks for the biome of the same block once per kind of particle. */
@Pseudo
@Mixin(targets = "pigcart.particlerain.ParticleSpawner", remap = false)
abstract class RainBiomeMixin {
    @Unique private static Holder<Biome> rimtownqol$biome;
    @Unique private static ClientLevel rimtownqol$level;
    @Unique private static long rimtownqol$block, rimtownqol$tick;

    @WrapOperation(method = "tickBlockFX", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getBiome(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/core/Holder;"), remap = false)
    private static Holder<Biome> rimtownqol$once(ClientLevel level, BlockPos pos, Operation<Holder<Biome>> original) {
        long block = pos.asLong(), tick = level.getGameTime();
        if (!Tweaks.ON || rimtownqol$biome == null || rimtownqol$level != level || rimtownqol$block != block || rimtownqol$tick != tick) {
            rimtownqol$biome = original.call(level, pos);
            rimtownqol$level = level; rimtownqol$block = block; rimtownqol$tick = tick;
        }
        return rimtownqol$biome;
    }
}
