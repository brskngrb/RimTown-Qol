package local.rimtownqol.ponder;

import net.createmod.ponder.foundation.instruction.FadeIntoSceneInstruction;
import net.minecraft.core.Direction;

/** Lets an {@link ItemElement} grow into the scene. */
final class ShowItem extends FadeIntoSceneInstruction<ItemElement> {
    ShowItem(int ticks, ItemElement element) { super(ticks, Direction.DOWN, element); }

    @Override
    protected Class<ItemElement> getElementClass() { return ItemElement.class; }
}
