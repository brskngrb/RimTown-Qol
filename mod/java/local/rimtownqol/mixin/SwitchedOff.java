package local.rimtownqol.mixin;

import java.util.List;
import java.util.Set;
import local.rimtownqol.Feature;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;

/** Leaves out the mixins of features that are switched off. */
public final class SwitchedOff implements IMixinConfigPlugin {
    @Override public boolean shouldApplyMixin(String target, String mixin) {
        return Feature.applies(mixin) && (!mixin.endsWith(".JustifiedTextMixin") || has(target, "tokenizeLiteral"))
            && (!mixin.endsWith(".BloodOverhangMixin") || has(target, "overhang") && has(target, "beyond"));
    }

    /** Relics 0.12.15 breaks Chinese lines itself, in a layout of another shape: there the mixin would only crash. */
    private static boolean has(String type, String method) {
        try {
            return MixinService.getService().getBytecodeProvider().getClassNode(type.replace('/', '.'), false).methods.stream().anyMatch(m -> m.name.equals(method));
        } catch (Exception missing) {
            return false;
        }
    }

    @Override public void onLoad(String p) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String t, ClassNode c, String m, IMixinInfo i) {}
    @Override public void postApply(String t, ClassNode c, String m, IMixinInfo i) {}
}
