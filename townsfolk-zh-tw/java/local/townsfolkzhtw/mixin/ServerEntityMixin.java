package local.townsfolkzhtw.mixin;

import java.util.List;
import local.townsfolkzhtw.Folk;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Villagers are translated on their way to the players; the server's own copy stays as it is. */
@Mixin(ServerEntity.class)
abstract class ServerEntityMixin {
    @Shadow @Final private Entity entity;

    @ModifyArg(method = {"sendPairingData", "sendDirtyEntityData"}, index = 1, require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/protocol/game/ClientboundSetEntityDataPacket;<init>(ILjava/util/List;)V"))
    private List<SynchedEntityData.DataValue<?>> townsfolkzhtw$folk(List<SynchedEntityData.DataValue<?>> data) { return Folk.sent(entity, data); }
}
