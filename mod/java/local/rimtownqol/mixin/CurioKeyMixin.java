package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Curios remembers what it found, but under a name it writes out anew from all components of the item each time it is asked. */
@Pseudo
@Mixin(targets = "top.theillusivec4.curios.common.capability.CurioInventoryCapability", remap = false)
abstract class CurioKeyMixin {
    @Unique private static final Map<Item, String> rimtownqol$keys = new ConcurrentHashMap<>();

    /** Both of these ask for the plain item, whose components do not change while the game runs. */
    @WrapOperation(method = {"findFirstCurio(Lnet/minecraft/world/item/Item;)Ljava/util/Optional;", "findCurios(Lnet/minecraft/world/item/Item;)Ljava/util/List;"}, remap = false,
            at = @At(value = "INVOKE", target = "Ltop/theillusivec4/curios/Curios;itemCacheKey(Lnet/minecraft/world/item/ItemStack;)Ljava/lang/String;"))
    private String rimtownqol$sameKey(ItemStack plain, Operation<String> original) {
        String known = rimtownqol$keys.get(plain.getItem());
        if (known == null) rimtownqol$keys.put(plain.getItem(), known = original.call(plain));
        return known;
    }
}
