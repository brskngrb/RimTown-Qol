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
import net.minecraft.network.Connection;
import net.minecraft.server.network.ServerConnectionListener;

@Mixin(ServerConnectionListener.class)
abstract class ConnectionsMixin {
    /** The game disconnects a player whose tick throws an exception. This does the same for errors. */
    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/network/Connection;tick()V"))
    private void tickguard$connection(Connection c, Operation<Void> original) { try { original.call(c); } catch (Error t) { Guard.caught("Ticking a player's connection", "", t); throw new RuntimeException(t); } }
}
