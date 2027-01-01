package local.rimtownqol;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;
import org.spongepowered.asm.mixin.transformer.ext.Extensions;
import org.spongepowered.asm.mixin.transformer.ext.IExtension;
import org.spongepowered.asm.mixin.transformer.ext.ITargetClassContext;
import org.objectweb.asm.tree.ClassNode;

/**
 * Leaves out mixins of other mods that no longer fit the mod they change, which would stop the game as soon as their target
 * is loaded. One that fits again after an update is applied as usual.
 */
public final class OutdatedMixins implements IExtension {
    private static final Logger LOG = LoggerFactory.getLogger("RimTownQoL");
    /** MoreMekasuitModules 1.2: speeds up reload animations, but TaCZ 1.2.0 has another clock. Crashed when a gun was first drawn. */
    private static final Map<String, String> MIXIN_BY_TARGET = Map.of(
        "com/tacz/guns/api/client/animation/ObjectAnimationRunner", "moremekasuitmodules.mixin.tacz.MixinObjectAnimationRunner");

    /** Has to run while mixin configs are being selected: later additions are not asked. */
    public static void register() {
        try {
            if (MixinEnvironment.getCurrentEnvironment().getActiveTransformer() instanceof IMixinTransformer transformer
                && transformer.getExtensions() instanceof Extensions extensions) extensions.add(new OutdatedMixins());
        } catch (RuntimeException | LinkageError e) {
            LOG.warn("Could not look after outdated mixins", e);
        }
    }

    @Override public boolean checkActive(MixinEnvironment environment) { return true; }

    @Override public void preApply(ITargetClassContext context) {
        ClassNode target = context.getClassNode();
        String suspect = MIXIN_BY_TARGET.get(target.name);
        if (suspect == null) return;
        try {
            mixins(context).removeIf(mixin -> mixin.getClassName().equals(suspect) && isOutdated(mixin, target));
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOG.warn("Could not look into the mixins of {}", target.name, e);
        }
    }

    private static boolean isOutdated(IMixinInfo mixin, ClassNode target) {
        if (InjectionPoints.allFound(mixin.getClassNode(0), target)) return false;
        LOG.warn("Leaving out {}: it does not fit {}", mixin.getClassName(), target.name);
        return true;
    }

    @SuppressWarnings("unchecked")
    private static Collection<IMixinInfo> mixins(ITargetClassContext context) throws ReflectiveOperationException {
        Field mixins = context.getClass().getDeclaredField("mixins");
        mixins.setAccessible(true);
        return (Collection<IMixinInfo>) mixins.get(context);
    }

    @Override public void postApply(ITargetClassContext context) {}
    @Override public void export(MixinEnvironment environment, String name, boolean force, ClassNode node) {}
}
