package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Optional;
import local.rimtownqol.NoCurio;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

/** SuperbWarfare searches all curio slots for its parachute, IFF, goggles and dog tag many times per frame. */
@Pseudo
@Mixin(targets = {"com.atsuishio.superbwarfare.item.curio.ParachuteItem$Companion", "com.atsuishio.superbwarfare.client.overlay.IFFOverlay",
        "com.atsuishio.superbwarfare.client.overlay.KillMessageOverlay", "com.atsuishio.superbwarfare.event.ClientEventHandler"}, remap = false)
abstract class WarfareCurioMixin {
    @WrapOperation(method = {"isParachuteOpen$lambda$3", "isParachuteVisible$lambda$9", "render$lambda$0", "shouldRenderDogTagIcon$lambda$12", "hasThermalImagingGoggles$lambda$0"},
            at = @At(value = "INVOKE", target = "Ltop/theillusivec4/curios/api/type/capability/ICuriosItemHandler;findFirstCurio(Lnet/minecraft/world/item/Item;)Ljava/util/Optional;"), remap = false)
    private static Optional<?> rimtownqol$notAgain(ICuriosItemHandler worn, Item item, Operation<Optional<?>> original) {
        return NoCurio.find(worn.getWearer(), item, () -> (Optional) original.call(worn, item));
    }
}
