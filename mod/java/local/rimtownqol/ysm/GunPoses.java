package local.rimtownqol.ysm;

import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IGun;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** What the poses need to know of TaCZ guns. */
final class GunPoses {
    static ResourceLocation gun(ItemStack stack) {
        IGun gun = IGun.getIGunOrNull(stack);
        return gun == null ? null : gun.getGunId(stack);
    }

    static boolean busy(LivingEntity entity) {
        IGunOperator gun = IGunOperator.fromLivingEntity(entity);
        return gun.getSynReloadState().getCountDown() > 0 || gun.getSynMeleeCoolDown() > 0;
    }

    private GunPoses() {}
}
