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
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerFunctionManager;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.PlayerChunkSender;
import net.minecraft.server.network.ServerConnectionListener;
import net.minecraft.server.players.PlayerList;

@Mixin(MinecraftServer.class)
abstract class ServerMixin {
    /** The last net: whatever none of the finer ones caught. */
    @WrapOperation(method = "runServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;tickServer(Ljava/util/function/BooleanSupplier;)V"))
    private void tickguard$tick(MinecraftServer server, BooleanSupplier time, Operation<Void> original) {
        try { original.call(server, time); Guard.worked("server"); } catch (Throwable t) { Guard.broke("Server tick", "server", t); }
    }

    @WrapOperation(method = "tickChildren", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;tick(Ljava/util/function/BooleanSupplier;)V"))
    private void tickguard$world(ServerLevel level, BooleanSupplier time, Operation<Void> original) {
        try { original.call(level, time); Guard.worked(level.dimension()); } catch (Throwable t) {
            ((HandlingTick) level).tickguard$setHandlingTick(false); ((TickingBlocks) level).tickguard$setTickingBlockEntities(false);
            Guard.broke("Ticking world", level.dimension(), t);
        }
    }

    @WrapOperation(method = "tickChildren", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/ServerFunctionManager;tick()V"))
    private void tickguard$functions(ServerFunctionManager m, Operation<Void> original) { try { original.call(m); } catch (Throwable t) { Guard.caught("Ticking functions", "", t); } }

    @WrapOperation(method = "tickChildren", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerConnectionListener;tick()V"))
    private void tickguard$connections(ServerConnectionListener c, Operation<Void> original) { try { original.call(c); } catch (Throwable t) { Guard.caught("Ticking connections", "", t); } }

    @WrapOperation(method = "tickChildren", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/PlayerList;tick()V"))
    private void tickguard$players(PlayerList p, Operation<Void> original) { try { original.call(p); } catch (Throwable t) { Guard.caught("Ticking player list", "", t); } }

    @WrapOperation(method = "tickChildren", at = @At(value = "INVOKE", target = "Ljava/lang/Runnable;run()V"))
    private void tickguard$tickable(Runnable r, Operation<Void> original) { try { original.call(r); } catch (Throwable t) { Guard.caught("Ticking server part", r.getClass().getName(), t); } }

    @WrapOperation(method = "tickChildren", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/PlayerChunkSender;sendNextChunks(Lnet/minecraft/server/level/ServerPlayer;)V"))
    private void tickguard$chunks(PlayerChunkSender s, ServerPlayer p, Operation<Void> original) { try { original.call(s, p); } catch (Throwable t) { Guard.caught("Sending chunks", p.getScoreboardName(), t); } }

    /** The game itself catches exceptions here, but not errors such as a missing method. */
    @WrapMethod(method = "doRunTask(Lnet/minecraft/server/TickTask;)V")
    private void tickguard$task(TickTask task, Operation<Void> original) { try { original.call(task); } catch (Error t) { Guard.caught("Running a task", "", t); } }
}
