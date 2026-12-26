package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.rimtownqol.BottledMimics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "firis.mobbottle.common.blockentity.MobBottleBlockEntity", remap = false)
abstract class BottledMimicMixin {
    @WrapOperation(method = "getRenderEntity", at = @At(value = "INVOKE", target = "Lfiris/mobbottle/common/helper/FirisEntityHelper;createEntityFromTag(Lnet/minecraft/nbt/CompoundTag;Lnet/minecraft/world/level/Level;)Lnet/minecraft/world/entity/Entity;"), remap = false)
    private Entity rimtownqol$dressed(CompoundTag tag, Level level, Operation<Entity> create) { return BottledMimics.shown(create.call(tag, level)); }
}
