package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.List;
import local.rimtownqol.Tweaks;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

/** The helium flamingo is searched for in all curios each time a player is asked whether they swim, many times a tick. */
@Pseudo
@Mixin(targets = "it.hurts.shatterbyte.reliquified_artifacts.items.charm.HeliumFlamingoItem", remap = false)
abstract class FlamingoMixin {
    @Unique private static final Tweaks.Without rimtownqol$flamingo = new Tweaks.Without();

    @WrapMethod(method = "getSlots", remap = false)
    private static List<?> rimtownqol$slots(Player player, Operation<List<?>> original) {
        return rimtownqol$flamingo.test(player, who -> !original.call(player).isEmpty()) ? List.of() : original.call(player);
    }
}
