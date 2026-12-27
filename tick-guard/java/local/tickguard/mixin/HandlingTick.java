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

@Mixin(ServerLevel.class)
interface HandlingTick { @Accessor("handlingTick") void tickguard$setHandlingTick(boolean on); }
