package local.rimtownqol.mixin;

import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import java.lang.reflect.Field;
import local.rimtownqol.polymorph.ChoiceTray;
import local.rimtownqol.polymorph.HandsOnPolymorph;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {
    "com.pockyl.handson_vanilla.client.CraftingTableBehavior",
    "com.pockyl.handson_vanilla.client.FurnaceBehavior",
    "com.pockyl.handson_vanilla.client.SmithingTableBehavior"
}, remap = false)
abstract class ChoosingStationMixin {
    @Inject(method = "onSceneReady", at = @At("TAIL"), remap = false, require = 0)
    private void hop$ready(StationView view, CallbackInfo ci) {
        try {
            Field choice = getClass().getDeclaredField("choice");
            choice.setAccessible(true);
            if (choice.get(this) instanceof ChoiceTray holder) holder.hop$tray().ready(view, (StationBehavior) this);
        } catch (ReflectiveOperationException | RuntimeException e) {
            HandsOnPolymorph.LOG.error("This Hands-On Vanilla is laid out differently; its own recipe choice stays", e);
        }
    }
}
