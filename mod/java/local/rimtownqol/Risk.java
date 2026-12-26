package local.rimtownqol;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Infusion instability as a number, in the colour of the word Thaumcraft would have used for it. */
public final class Risk {
    /** key ends in the full instability, because the mixins lift Thaumcraft's reduction to six ranks. */
    public static MutableComponent text(String key) {
        int value = Integer.parseInt(key.substring(key.lastIndexOf('.') + 1));
        MutableComponent word = Component.translatable("tc.inst." + Math.clamp(value / 2, 0, 5));
        if (!PlusConfig.riskNumber()) return word;
        String text = word.getString();
        return Component.literal((text.startsWith("\u00a7") && text.length() > 1 ? text.substring(0, 2) : "") + value);
    }

    private Risk() {}
}
