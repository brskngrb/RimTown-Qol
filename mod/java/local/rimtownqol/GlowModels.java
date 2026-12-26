package local.rimtownqol;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

/** Tells which models use a texture that Continuity has a glowing layer for. When unsure the answer is yes. */
public final class GlowModels {
    private record Glowing(Set<ResourceLocation> sprites, Set<String> namespaces) {}

    private static volatile Glowing glowing;

    /** Continuity found these glowing sprites (sprite to glow layer) for the model atlas. */
    public static void found(Map<ResourceLocation, ResourceLocation> sprites) {
        glowing = sprites == null ? null : new Glowing(Set.copyOf(sprites.keySet()), sprites.keySet().stream().map(ResourceLocation::getNamespace).collect(Collectors.toUnmodifiableSet()));
    }

    public static boolean needsGlow(BakedModel model, ResourceLocation id, ModelResourceLocation top) {
        Glowing known = glowing;
        if (known == null || model == null) return true;
        if (model.getClass() == SimpleBakedModel.class) {
            RandomSource random = RandomSource.create(0);
            if (uses(known, model, null, random)) return true;
            for (Direction side : Direction.values()) if (uses(known, model, side, random)) return true;
            return false;
        }
        if (id == null && top == null) return true;
        return id != null && known.namespaces.contains(id.getNamespace()) || top != null && known.namespaces.contains(top.id().getNamespace());
    }

    @SuppressWarnings("deprecation")
    private static boolean uses(Glowing known, BakedModel model, Direction side, RandomSource random) {
        for (BakedQuad quad : model.getQuads(null, side, random)) if (known.sprites.contains(quad.getSprite().contents().name())) return true;
        return false;
    }

    private GlowModels() {}
}
