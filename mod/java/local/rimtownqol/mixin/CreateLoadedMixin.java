package local.rimtownqol.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import local.rimtownqol.PerTick;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The cat mod goes through the whole mod list to see whether Create is there: for every entity each tick, and several times
 * per cat and frame. The check itself is loaded too early to be changed, so its answer is kept where it is asked for often.
 */
@Pseudo
@Mixin(targets = {
    "cn.laowu.mod.CommonEvents",
    "cn.laowu.mod.CareerCatBehavior",
    "cn.laowu.mod.CatLogisticsBehavior",
    "cn.laowu.mod.CatMountTool",
    "cn.laowu.mod.client.CatClientTextures",
    "cn.laowu.mod.client.CatLaserEffects",
    "cn.laowu.mod.client.CatStatsGoggleOverlay",
    "cn.laowu.mod.client.CatWorldTarget",
    "cn.laowu.mod.client.HissingCatModel",
    "cn.laowu.mod.client.HissingCatRenderer"
}, remap = false)
abstract class CreateLoadedMixin {
    @WrapOperation(method = "*", at = @At(value = "INVOKE", target = "Lcn/laowu/mod/compat/create/CreateIntegration;isLoaded()Z", remap = false), remap = false, require = 0)
    private static boolean rimtownqol$once(Operation<Boolean> original) {
        return PerTick.on ? PerTick.create(() -> original.call()) : original.call();
    }
}
