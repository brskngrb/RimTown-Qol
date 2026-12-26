package local.rimtownqol.ysmmixin;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Yes Steve Model renames its classes with every build, so its mixins apply to the one build they were made for. */
public final class OnlyKnownVersion implements IMixinConfigPlugin {
    private static final String KNOWN = "2.6.5-neoforge+mc1.21.1";
    public static boolean known() {
        var file = LoadingModList.get().getModFileById("yes_steve_model");
        return file != null && file.versionString().equals(KNOWN);
    }

    @Override public boolean shouldApplyMixin(String target, String mixin) {
        return known() && local.rimtownqol.Feature.applies(mixin);
    }
    @Override public void onLoad(String p) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String t, ClassNode c, String m, IMixinInfo i) {}
    @Override public void postApply(String t, ClassNode c, String m, IMixinInfo i) {}
}
