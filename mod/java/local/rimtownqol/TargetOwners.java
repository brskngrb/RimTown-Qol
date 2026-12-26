package local.rimtownqol;

import com.mojang.blaze3d.pipeline.RenderTarget;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.stream.Collectors;

public final class TargetOwners {
    private static final Map<RenderTarget, String> OWNERS = Collections.synchronizedMap(new WeakHashMap<>());

    public static void made(RenderTarget target) {
        OWNERS.put(target, target.getClass().getSimpleName() + " by " + StackWalker.getInstance().walk(frames -> frames.skip(2)
            .filter(f -> !f.getClassName().endsWith(".PostChain") && !f.getClassName().endsWith("RenderTarget") && !f.getClassName().endsWith("TextureTarget")).limit(5)
            .map(f -> f.getClassName().replaceFirst(".*\\.(?=[^.]+\\.[^.]+$)", "") + "." + f.getMethodName()).collect(Collectors.joining(" < "))));
    }

    static void name(Map<Integer, String> names) {
        synchronized (OWNERS) {
            OWNERS.forEach((target, owner) -> {
                if (target.getColorTextureId() > 0) names.putIfAbsent(target.getColorTextureId(), "colour of " + owner);
                if (target.getDepthTextureId() > 0) names.putIfAbsent(target.getDepthTextureId(), "depth of " + owner);
            });
        }
    }

    private TargetOwners() {}
}
