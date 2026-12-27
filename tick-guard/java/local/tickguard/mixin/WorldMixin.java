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
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.entity.EntityTickList;
import net.minecraft.world.level.material.Fluid;

@Mixin(ServerLevel.class)
abstract class WorldMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/entity/EntityTickList;forEach(Ljava/util/function/Consumer;)V"))
    private void tickguard$entities(EntityTickList list, Consumer<Entity> each, Operation<Void> original) {
        original.call(list, (Consumer<Entity>) e -> { if (Guard.paused(e)) return; try { each.accept(e); } catch (Throwable t) { Guard.failed(e, t); } });
    }

    /** So that a failing rider is not blamed on what it rides. */
    @WrapMethod(method = "tickPassenger")
    private void tickguard$rider(Entity vehicle, Entity rider, Operation<Void> original) {
        if (Guard.paused(rider)) return;
        try { original.call(vehicle, rider); } catch (Throwable t) { Guard.failed(rider, t); }
    }

    @WrapMethod(method = "tickBlock")
    private void tickguard$block(BlockPos pos, Block block, Operation<Void> original) { try { original.call(pos, block); } catch (Throwable t) { Guard.caught("Scheduled block tick", (ServerLevel) (Object) this, pos, t); } }

    @WrapMethod(method = "tickFluid")
    private void tickguard$fluid(BlockPos pos, Fluid fluid, Operation<Void> original) { try { original.call(pos, fluid); } catch (Throwable t) { Guard.caught("Scheduled fluid tick", (ServerLevel) (Object) this, pos, t); } }

    @WrapMethod(method = "tickChunk")
    private void tickguard$chunk(LevelChunk chunk, int speed, Operation<Void> original) { try { original.call(chunk, speed); } catch (Throwable t) { Guard.caught("Random ticks of a chunk", (ServerLevel) (Object) this, chunk.getPos().getWorldPosition(), t); } }

    @WrapMethod(method = "tickCustomSpawners")
    private void tickguard$spawners(boolean monsters, boolean animals, Operation<Void> original) { try { original.call(monsters, animals); } catch (Throwable t) { Guard.caught("Custom spawners", (ServerLevel) (Object) this, null, t); } }
}
