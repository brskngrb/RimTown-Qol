package local.rimtownqol.mixin;

import java.util.List;
import java.util.Set;
import local.rimtownqol.Feature;
import local.rimtownqol.ForeignMixins;
import local.rimtownqol.VehicleSearchPatch;
import net.neoforged.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.service.MixinService;
import org.slf4j.LoggerFactory;

/** Leaves out the mixins of features that are switched off. */
public final class SwitchedOff implements IMixinConfigPlugin {
    /** Made here because no class may be loaded for the first time while mixins are being applied. */
    private final VehicleSearchPatch vehicleSearch = new VehicleSearchPatch();

    @Override public boolean shouldApplyMixin(String target, String mixin) {
        return Feature.applies(mixin) && (!mixin.endsWith(".JustifiedTextMixin") || has(target, "tokenizeLiteral"))
            && (!mixin.endsWith(".BloodMatchMixin") || has(target, "overhang") && has(target, "beyond") && has(target, "facing") && has(target, "score"))
            && (!mixin.endsWith(".BloodSpaceMixin") || has(target, "accept") && has(target, "removeChunk"))
            && (!mixin.endsWith(".EnchantmentNotesMixin") || LoadingModList.get().getModFileById("enchdesc") != null);
    }

    /** Relics 0.12.15 breaks Chinese lines itself, in a layout of another shape: there the mixin would only crash. */
    private static boolean has(String type, String method) {
        try {
            return MixinService.getService().getBytecodeProvider().getClassNode(type.replace('/', '.'), true).methods.stream().anyMatch(m -> m.name.equals(method));
        } catch (ClassNotFoundException missing) {
            return false;
        } catch (Exception e) {
            LoggerFactory.getLogger("RimTownQoL").warn("Could not look into {}, leaving it alone", type, e);
            return false;
        }
    }

    @Override public void onLoad(String p) { ForeignMixins.register(); }
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String t, ClassNode c, String m, IMixinInfo i) {}
    @Override public void postApply(String t, ClassNode c, String m, IMixinInfo i) {
        if (m.endsWith(".VehicleHitMixin")) vehicleSearch.apply(c);
    }
}
