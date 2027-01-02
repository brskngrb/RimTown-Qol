package local.rimtownqol;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.transformer.IMixinTransformer;
import org.spongepowered.asm.mixin.transformer.ext.Extensions;
import org.spongepowered.asm.mixin.transformer.ext.IExtension;
import org.spongepowered.asm.mixin.transformer.ext.ITargetClassContext;

/**
 * Keeps mixins of another mod that do not fit the version of the mod they change from stopping the game. What still fits
 * is applied as usual.
 */
public final class ForeignMixins implements IExtension {
    private static final Logger LOG = LoggerFactory.getLogger("RimTownQoL");
    /** MoreMekasuitModules 1.2: its faster reload animations do not fit TaCZ 1.2.0. Crashed when a gun was first drawn. */
    private static final String CONFIG = "moremekasuitmodules.mixins.json", PACKAGE = ".tacz.";

    /** Has to run while mixin configs are being selected: later additions are not asked. */
    public static void register() {
        try {
            if (MixinEnvironment.getCurrentEnvironment().getActiveTransformer() instanceof IMixinTransformer transformer
                && transformer.getExtensions() instanceof Extensions extensions) extensions.add(new ForeignMixins());
            else LOG.warn("Could not look after the mixins of other mods");
        } catch (RuntimeException | LinkageError e) {
            LOG.warn("Could not look after the mixins of other mods", e);
        }
    }

    @Override public boolean checkActive(MixinEnvironment environment) { return true; }

    @Override public void preApply(ITargetClassContext context) {
        try {
            for (IMixinInfo mixin : mixins(context)) if (isFragile(mixin)) {
                OptionalHooks.apply(node(mixin));
                LOG.info("{} may leave out what does not fit {}", mixin.getClassName(), context.getClassNode().name);
            }
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOG.warn("Could not look into the mixins of {}", context.getClassNode().name, e);
        }
    }

    private static boolean isFragile(IMixinInfo mixin) {
        return mixin.getConfig().getName().equals(CONFIG) && mixin.getClassName().contains(PACKAGE);
    }

    @SuppressWarnings("unchecked")
    private static Collection<IMixinInfo> mixins(ITargetClassContext context) throws ReflectiveOperationException {
        return (Collection<IMixinInfo>) field(context, "mixins");
    }

    /** What is applied: IMixinInfo.getClassNode only gives a copy. */
    private static ClassNode node(IMixinInfo mixin) throws ReflectiveOperationException {
        Method state = mixin.getClass().getDeclaredMethod("getState");
        state.setAccessible(true);
        return (ClassNode) field(state.invoke(mixin), "classNode");
    }

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!field.getName().equals(name)) continue;
                field.setAccessible(true);
                return field.get(owner);
            }
        }
        throw new NoSuchFieldException(name);
    }

    @Override public void postApply(ITargetClassContext context) {}
    @Override public void export(MixinEnvironment environment, String name, boolean force, ClassNode node) {}
}
