package local.rimtownqol;

import dev.tc4port.thaumcraft.common.ScanManager;
import dev.tc4port.thaumcraft.research.ScanTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

/**
 * The server names what the Thaumometer is looking at. Some mods (TaCZ, for one) only know the real name of an item on
 * the client, so the server sends a key no language file has. Such a name is looked up again here.
 */
public final class LensName {
    private static Component asked, answer;
    private static int tick = -1;

    public static Component of(Component name) {
        var player = Minecraft.getInstance().player;
        if (!Feature.LENS_NAMES.on() || player == null || name == null || !untranslated(name)) return name;
        if (name != asked || tick != player.tickCount) {
            asked = name;
            tick = player.tickCount;
            answer = name;
            ScanTarget target = ScanManager.findTarget(player);
            // The crosshair may already be on something else than what the server answered for.
            if (target != null && !target.objectStack().isEmpty()
                    && target.objectStack().getDescriptionId().equals(((TranslatableContents) name.getContents()).getKey())
                    && !untranslated(target.objectStack().getHoverName())) answer = target.objectStack().getHoverName();
        }
        return answer;
    }

    private static boolean untranslated(Component name) {
        return name.getContents() instanceof TranslatableContents t && t.getFallback() == null && !Language.getInstance().has(t.getKey());
    }

    private LensName() {}
}
