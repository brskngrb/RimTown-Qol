package local.rimtownqol.ponder;

import com.mojang.blaze3d.vertex.PoseStack;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.foundation.element.AnimatedSceneElementBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** The model of an item, standing in for a block that is only drawn in the real world: aura nodes and the runic matrix. */
final class ItemElement extends AnimatedSceneElementBase {
    private final ItemStack stack;
    private final Vec3 center;
    private final float size;

    ItemElement(ItemStack stack, Vec3 center, float size) {
        this.stack = stack;
        this.center = center;
        this.size = size;
    }

    @Override
    protected void renderLast(PonderLevel level, MultiBufferSource buffers, GuiGraphics graphics, float fade, float partialTick) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(center.x, center.y, center.z);
        pose.scale(size * fade, size * fade, size * fade);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.NONE, lightCoordsFromFade(fade), OverlayTexture.NO_OVERLAY, pose, buffers, level, 0);
        pose.popPose();
    }
}
