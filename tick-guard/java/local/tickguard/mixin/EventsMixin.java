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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.EventHooks;

@Mixin(value = EventHooks.class, remap = false)
abstract class EventsMixin {
    @WrapMethod(method = "fireServerTickPre")
    private static void tickguard$serverPre(BooleanSupplier time, MinecraftServer server, Operation<Void> original) { try { original.call(time, server); } catch (Throwable t) { Guard.caught("ServerTickEvent.Pre of a mod", "", t); } }

    @WrapMethod(method = "fireServerTickPost")
    private static void tickguard$serverPost(BooleanSupplier time, MinecraftServer server, Operation<Void> original) { try { original.call(time, server); } catch (Throwable t) { Guard.caught("ServerTickEvent.Post of a mod", "", t); } }

    @WrapMethod(method = "fireLevelTickPre")
    private static void tickguard$levelPre(Level level, BooleanSupplier time, Operation<Void> original) { try { original.call(level, time); } catch (Throwable t) { if (!(level instanceof ServerLevel)) throw t; Guard.caught("LevelTickEvent.Pre of a mod", level, null, t); } }

    @WrapMethod(method = "fireLevelTickPost")
    private static void tickguard$levelPost(Level level, BooleanSupplier time, Operation<Void> original) { try { original.call(level, time); } catch (Throwable t) { if (!(level instanceof ServerLevel)) throw t; Guard.caught("LevelTickEvent.Post of a mod", level, null, t); } }
}
