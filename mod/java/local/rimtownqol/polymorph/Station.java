package local.rimtownqol.polymorph;

import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** How the button is worked into each station: the face it is drawn on, where, in what ink, and what the tray is made of. */
enum Station {
    CRAFTING(true, -1.6F, 4.0F, 16.04F, 1.8F, 8, 1, 15.4F, 0xF0F0D3A0, 0xEB2E221A, 0xFF4CC95F, "spruce_planks"),
    FURNACE(false, -1.6F, 7.0F, 0.4F, 0.6F, 8, 1, 0.2F, 0xF0D8D8D8, 0xF0D8D8D8, 0xFF7BE08A, "furnace_top"),
    SMOKER(false, -1.6F, 7.0F, 0.4F, 0.6F, 8, 1, 0.2F, 0xF0E0D2B8, 0xF0E0D2B8, 0xFF7BE08A, "smoker_top"),
    BLAST(false, -1.6F, 7.0F, 0.4F, 0.6F, 8, 1, 0.2F, 0xF0E8E8E8, 0xF0E8E8E8, 0xFF7BE08A, "blast_furnace_top"),
    SMITHING(true, -14.3F, 8.6F, 16.04F, -16.6F, 8, -1, 15.4F, 0xE6C9CEDB, 0xE6C9CEDB, 0xFF7BE08A, "polished_deepslate");

    final boolean flat;
    final float buttonU, buttonV, buttonW, edgeU, middleV, boardW;
    final int side, ink, frame, chosen;
    final ResourceLocation board;

    Station(boolean flat, float buttonU, float buttonV, float buttonW, float edgeU, float middleV, int side, float boardW, int ink, int frame, int chosen, String board) {
        this.flat = flat; this.buttonU = buttonU; this.buttonV = buttonV; this.buttonW = buttonW;
        this.edgeU = edgeU; this.middleV = middleV; this.side = side; this.boardW = boardW; this.ink = ink; this.frame = frame; this.chosen = chosen;
        this.board = ResourceLocation.withDefaultNamespace("block/" + board);
    }

    static Station of(ResourceLocation id) {
        if (!id.getNamespace().equals("handson_vanilla")) return null;
        return switch (id.getPath()) {
            case "crafting_table" -> CRAFTING;
            case "furnace" -> FURNACE;
            case "smoker" -> SMOKER;
            case "blast_furnace" -> BLAST;
            case "smithing_table" -> SMITHING;
            default -> null;
        };
    }

    Layout layout(int count) { return new Layout(buttonU, buttonV, edgeU, middleV, side, count); }

    /** A point of the plane, in the scene. The viewer stands at the block's north side, so their right is west. */
    Vector3f point(float u, float v, float w) { return flat ? new Vector3f(-u, w, v) : new Vector3f(-u, v, -w); }

    /** Turns u, v, w into the scene's axes. */
    Quaternionf turn() {
        return new Quaternionf().setFromNormalized(new Matrix3f(point(1, 0, 0), point(0, 1, 0), point(0, 0, 1)));
    }
}
