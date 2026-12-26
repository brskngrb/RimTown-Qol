package local.rimtownqol.hemomixin;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Blood on Yes Steve Model players needs both mods, the YSM build whose names are known, and no separate hemoysm doing the same. */
public final class OnlyWhenNeeded implements IMixinConfigPlugin {
    public static boolean needed() {
        var mods = LoadingModList.get();
        var ysm = mods.getModFileById("yes_steve_model");
        return ysm != null && ysm.versionString().equals("2.6.5-neoforge+mc1.21.1") && mods.getModFileById("hemodynamics") != null && mods.getModFileById("hemoysm") == null;
    }
    @Override public boolean shouldApplyMixin(String target, String mixin) { return needed(); }
    @Override public void onLoad(String p) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String t, ClassNode c, String m, IMixinInfo i) {}
    @Override public void postApply(String t, ClassNode c, String m, IMixinInfo i) {}
}
