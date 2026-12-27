package local.tickguard.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import local.tickguard.Guard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.chunk.LevelChunk;

@Mixin(NaturalSpawner.class)
abstract class SpawnerMixin {
    @WrapMethod(method = "spawnForChunk")
    private static void tickguard$spawn(ServerLevel level, LevelChunk chunk, NaturalSpawner.SpawnState state, boolean friendly, boolean hostile, boolean rare, Operation<Void> original) {
        try { original.call(level, chunk, state, friendly, hostile, rare); } catch (Throwable t) { Guard.caught("Natural spawning", level, chunk.getPos().getWorldPosition(), t); }
    }
}
