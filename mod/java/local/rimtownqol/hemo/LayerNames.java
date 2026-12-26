package local.rimtownqol.hemo;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.RenderType;

/** A layer spells out all of its state to say its name, and is asked for it several times in every draw. It never changes. */
public final class LayerNames {
    private static final Map<RenderType, String> NAMES = new WeakHashMap<>();

    public static String of(RenderType layer) { return NAMES.computeIfAbsent(layer, RenderType::toString); }

    private LayerNames() {}
}
