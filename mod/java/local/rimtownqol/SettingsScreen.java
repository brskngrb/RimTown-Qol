package local.rimtownqol;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import java.util.Arrays;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;

/** NeoForge's settings screen, without what belongs to mods that are not installed. */
final class SettingsScreen extends ConfigurationScreen.ConfigurationSectionScreen {
    /** "" on the first page, "features" or "fixes" on the ones that list mods. */
    private final String group;

    static Screen open(ModContainer mod, Screen parent) {
        return new ConfigurationScreen(mod, parent, SettingsScreen::new);
    }

    private SettingsScreen(Screen parent, ModConfig.Type type, ModConfig config, Component title) {
        super(parent, type, config, title, (context, key, element) -> {
            if (key.equals("skippedVersion")) return null;
            Feature feature = Feature.of(key);
            return feature == null || feature.possible() ? element : null;
        });
        group = "";
    }

    private SettingsScreen(SettingsScreen from, String key, UnmodifiableConfig specs, UnmodifiableConfig values) {
        super(from.context, from, specs.valueMap(), key, values.entrySet(), Component.translatable(from.getTranslationKey(key)));
        group = key;
    }

    @Override
    protected Element createSection(String key, UnmodifiableConfig specs, UnmodifiableConfig values) {
        if (Arrays.stream(Feature.values()).noneMatch(f -> f.possible() && (f.section.group.equals(group) && f.section.key.equals(key) || group.isEmpty() && f.section.group.equals(key)))) return null;
        // Left to itself it would open a plain page, which hides nothing.
        if (group.isEmpty()) sectionCache.computeIfAbsent(key, k -> new SettingsScreen(this, key, specs, values).rebuild());
        return super.createSection(key, specs, values);
    }
}
