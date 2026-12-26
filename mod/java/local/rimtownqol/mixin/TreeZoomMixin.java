package local.rimtownqol.mixin;

import local.rimtownqol.PlusConfig;
import local.rimtownqol.TreeZoom;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * viewWidth and viewHeight become the size of the visible part of the map, in map units, so Thaumcraft's own scrolling
 * limits, saved position and navigation stay right. Only drawing and the mouse convert between map and screen.
 */
@Pseudo
@Mixin(targets = "dev.tc4port.thaumcraft.client.ResearchBrowserScreen", remap = false)
abstract class TreeZoomMixin implements TreeZoom {
    @Shadow(remap = false) private int treeLeft, treeTop, treeWidth, treeHeight, viewWidth, viewHeight;
    @Shadow(remap = false) private double offsetX, offsetY;
    @Shadow(remap = false) private boolean draggingMap;
    @Shadow(remap = false) private void clampMap() {}
    @Unique private double rimtownqol$zoom = 1;

    @Unique private int rimtownqol$frameW() { return treeWidth - 32; }
    @Unique private int rimtownqol$frameH() { return treeHeight - 34; }

    @Override
    public void rimtownqol$zoomAt(double x, double y) {
        double dx = Mth.clamp(x - treeLeft - 16, 0, rimtownqol$frameW()), dy = Mth.clamp(y - treeTop - 17, 0, rimtownqol$frameH());
        double mapX = offsetX + dx / rimtownqol$zoom, mapY = offsetY + dy / rimtownqol$zoom;
        rimtownqol$zoom = PlusConfig.treeZoom();
        viewWidth = Mth.ceil(rimtownqol$frameW() / rimtownqol$zoom);
        viewHeight = Mth.ceil(rimtownqol$frameH() / rimtownqol$zoom);
        offsetX = mapX - dx / rimtownqol$zoom;
        offsetY = mapY - dy / rimtownqol$zoom;
        clampMap();
    }

    @Redirect(method = "setTreeBounds", at = @At(value = "FIELD", target = "Ldev/tc4port/thaumcraft/client/ResearchBrowserScreen;viewWidth:I", opcode = Opcodes.PUTFIELD, remap = false), require = 1, remap = false)
    private void rimtownqol$mapWidth(@Coerce Object self, int value) {
        rimtownqol$zoom = PlusConfig.treeZoom();
        viewWidth = Mth.ceil(value / rimtownqol$zoom);
    }

    @Redirect(method = "setTreeBounds", at = @At(value = "FIELD", target = "Ldev/tc4port/thaumcraft/client/ResearchBrowserScreen;viewHeight:I", opcode = Opcodes.PUTFIELD, remap = false), require = 1, remap = false)
    private void rimtownqol$mapHeight(@Coerce Object self, int value) {
        viewHeight = Mth.ceil(value / rimtownqol$zoom);
    }

    @Redirect(method = {"drawTreeFrame", "mouseClicked"}, at = @At(value = "FIELD", target = "Ldev/tc4port/thaumcraft/client/ResearchBrowserScreen;viewWidth:I", opcode = Opcodes.GETFIELD, remap = false), require = 2, remap = false)
    private int rimtownqol$screenWidth(@Coerce Object self) {
        return rimtownqol$frameW();
    }

    @Redirect(method = {"drawTreeFrame", "mouseClicked"}, at = @At(value = "FIELD", target = "Ldev/tc4port/thaumcraft/client/ResearchBrowserScreen;viewHeight:I", opcode = Opcodes.GETFIELD, remap = false), require = 2, remap = false)
    private int rimtownqol$screenHeight(@Coerce Object self) {
        return rimtownqol$frameH();
    }

    @Redirect(method = "renderTree", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;enableScissor(IIII)V", remap = false), require = 1, remap = false)
    private void rimtownqol$begin(GuiGraphics graphics, int x, int y, int right, int bottom) {
        graphics.enableScissor(x, y, x + rimtownqol$frameW(), y + rimtownqol$frameH());
        float zoom = (float) rimtownqol$zoom;
        graphics.pose().pushPose();
        graphics.pose().translate(x * (1 - zoom), y * (1 - zoom), 0);
        graphics.pose().scale(zoom, zoom, 1);
    }

    @Redirect(method = "renderTree", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;disableScissor()V", remap = false), require = 1, remap = false)
    private void rimtownqol$end(GuiGraphics graphics) {
        graphics.pose().popPose();
        graphics.disableScissor();
    }

    @ModifyArg(method = "renderTree", at = @At(value = "INVOKE", target = "Ldev/tc4port/thaumcraft/client/ResearchBrowserScreen;drawNode(Lnet/minecraft/client/gui/GuiGraphics;Ldev/tc4port/thaumcraft/research/ResearchEntryDefinition;Ldev/tc4port/thaumcraft/data/PlayerKnowledgeData;IIII)V", remap = false), index = 5, require = 1, remap = false)
    private int rimtownqol$mouseX(int x) {
        return treeLeft + 16 + Mth.floor((x - treeLeft - 16) / rimtownqol$zoom);
    }

    @ModifyArg(method = "renderTree", at = @At(value = "INVOKE", target = "Ldev/tc4port/thaumcraft/client/ResearchBrowserScreen;drawNode(Lnet/minecraft/client/gui/GuiGraphics;Ldev/tc4port/thaumcraft/research/ResearchEntryDefinition;Ldev/tc4port/thaumcraft/data/PlayerKnowledgeData;IIII)V", remap = false), index = 6, require = 1, remap = false)
    private int rimtownqol$mouseY(int y) {
        return treeTop + 17 + Mth.floor((y - treeTop - 17) / rimtownqol$zoom);
    }

    @ModifyVariable(method = "mouseDragged", at = @At("HEAD"), argsOnly = true, ordinal = 2, require = 1, remap = false)
    private double rimtownqol$dragX(double drag) {
        return draggingMap ? drag / rimtownqol$zoom : drag;
    }

    @ModifyVariable(method = "mouseDragged", at = @At("HEAD"), argsOnly = true, ordinal = 3, require = 1, remap = false)
    private double rimtownqol$dragY(double drag) {
        return draggingMap ? drag / rimtownqol$zoom : drag;
    }
}
