package local.rimtownqol;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.lang.ref.WeakReference;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackRenderInfo;
import net.p3pp3rf1y.sophisticatedcore.init.ModCoreDataComponents;

/**
 * What a backpack looks like. Reading it makes every upgrade inside into an item again, and was done two or three times for each drawing.
 * Only for those who read it: the data it is kept under is never changed, a backpack that changes gets other data.
 */
public final class BackpackLooks {
    /** Weak keys are also compared by identity. What was read holds on to its key, so it has to be let go after a while. */
    private static final Cache<CustomData, BackpackRenderInfo> READ = CacheBuilder.newBuilder().weakKeys().maximumSize(256).expireAfterAccess(1, TimeUnit.MINUTES).build();
    private static WeakReference<ClientLevel> level = new WeakReference<>(null);

    public static BackpackRenderInfo of(ItemStack backpack, Operation<BackpackRenderInfo> read) {
        CustomData data = backpack.get(ModCoreDataComponents.RENDER_INFO_TAG);
        if (data == null || !Minecraft.getInstance().isSameThread()) return read.call(backpack);
        forgetOtherLevels();
        BackpackRenderInfo known = READ.getIfPresent(data);
        if (known == null) READ.put(data, known = read.call(backpack));
        return known;
    }

    /** Items belong to the registries of the server they were read on. */
    private static void forgetOtherLevels() {
        ClientLevel now = Minecraft.getInstance().level;
        if (level.get() == now) return;
        level = new WeakReference<>(now);
        READ.invalidateAll();
    }

    private BackpackLooks() {}
}
