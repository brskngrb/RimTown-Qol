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
import java.util.ArrayList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TickingBlockEntity;

@Mixin(Level.class)
abstract class BlockEntitiesMixin {
    @WrapOperation(method = "tickBlockEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/TickingBlockEntity;tick()V"))
    private void tickguard$tick(TickingBlockEntity b, Operation<Void> original) {
        if (!((Object) this instanceof ServerLevel level)) { original.call(b); return; }
        if (Guard.paused(level, b)) return;
        try { original.call(b); } catch (Throwable t) { Guard.failed(level, b, t); }
    }

    @WrapOperation(method = "tickBlockEntities", at = @At(value = "INVOKE", target = "Ljava/util/ArrayList;forEach(Ljava/util/function/Consumer;)V"))
    private void tickguard$load(ArrayList<BlockEntity> fresh, Consumer<BlockEntity> each, Operation<Void> original) {
        if (!((Object) this instanceof ServerLevel level)) { original.call(fresh, each); return; }
        original.call(fresh, (Consumer<BlockEntity>) b -> { try { each.accept(b); } catch (Throwable t) { Guard.loaded(level, b, t); } });
    }
}
