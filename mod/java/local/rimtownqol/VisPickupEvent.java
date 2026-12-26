package local.rimtownqol;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.obscuria.loot_journal.client.event.PickupEvent;
import dev.obscuria.loot_journal.client.renderer.PickupContext;
import dev.obscuria.loot_journal.client.theme.style.PickupStyle;
import dev.tc4port.thaumcraft.api.aspect.AspectApi;
import dev.tc4port.thaumcraft.api.aspect.AspectDefinition;
import dev.tc4port.thaumcraft.api.aspect.AspectId;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;

/** One line of vis in Loot Journal. */
final class VisPickupEvent implements PickupEvent {
    private final AbstractClientPlayer player;
    private final AspectId aspect;
    private int count;
    private PickupStyle style;

    VisPickupEvent(AbstractClientPlayer player, AspectId aspect, int count) { this.player = player; this.aspect = aspect; this.count = count; }

    @Override public Component getDisplayName() {
        AspectDefinition of = AspectApi.get(aspect);
        var name = Component.literal(of.name());
        return style != null && style.getText().getIgnoreFormatting().get() ? name : name.withStyle(s -> s.withColor(of.color() & 0xFFFFFF));
    }
    @Override public AbstractClientPlayer getPlayer() { return player; }
    @Override public boolean getSupportsTotalCount() { return true; }
    @Override public int getCount() { return count; }
    @Override public int getTotal() { return VisJournal.total(aspect); }
    @Override public void bindStyle(PickupStyle style) { this.style = style; }

    @Override public boolean mergeWith(PickupEvent other) {
        if (!(other instanceof VisPickupEvent vis) || vis.player != player || !vis.aspect.equals(aspect)) return false;
        count += vis.count;
        return true;
    }

    @Override public void renderIcon(PickupContext context) {
        AspectDefinition of = AspectApi.get(aspect);
        RenderSystem.enableBlend();
        context.pushModulate((of.color() >> 16 & 255) / 255F, (of.color() >> 8 & 255) / 255F, (of.color() & 255) / 255F);
        context.getRenderer().blit(of.texture(), -8, -8, 16, 16, 0, 0, 32, 32, 32, 32);
        context.popModulate();
        RenderSystem.disableBlend();
    }
}
