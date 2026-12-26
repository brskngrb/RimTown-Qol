package local.rimtownqol;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import java.util.Arrays;
import java.util.Collections;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;

/** NeoForge's settings screen, without what belongs to mods that are not installed, and with features and fixes under headings. */
final class SettingsScreen extends ConfigurationScreen.ConfigurationSectionScreen {
    /** The page of a mod, not the list of them. */
    private final boolean page;

    static Screen open(ModContainer mod, Screen parent) {
        return new ConfigurationScreen(mod, parent, SettingsScreen::new);
    }

    private SettingsScreen(Screen parent, ModConfig.Type type, ModConfig config, Component title) {
        super(parent, type, config, title, (context, key, element) -> shown(key) ? element : null);
        page = false;
    }

    private SettingsScreen(SettingsScreen from, String key, UnmodifiableConfig specs, UnmodifiableConfig values) {
        super(from.context, from, specs.valueMap(), key, values.entrySet(), Component.translatable(from.getTranslationKey(key)));
        page = !key.equals(Feature.Section.UPDATES.key);
    }

    private static boolean shown(String key) {
        Feature feature = Feature.of(key);
        return !key.equals("skippedVersion") && (feature == null || feature.possible());
    }

    @Override
    protected Element createSection(String key, UnmodifiableConfig specs, UnmodifiableConfig values) {
        if (Arrays.stream(Feature.values()).noneMatch(f -> f.section.key.equals(key) && f.possible())) return null;
        // Left to itself it would open a plain page.
        sectionCache.computeIfAbsent(key, k -> new SettingsScreen(this, key, specs, values).rebuild());
        return super.createSection(key, specs, values);
    }

    @Override
    protected ConfigurationScreen.ConfigurationSectionScreen rebuild() {
        super.rebuild();
        if (list == null || !page) return this;
        int features = 0, fixes = 0;
        for (var entry : context.entries()) {
            if (!shown(entry.getKey())) continue;
            Feature feature = Feature.of(entry.getKey());
            if (feature != null && feature.fix) fixes++; else features++;
        }
        // The fixes come last in the file.
        if (fixes > 0) heading("rimtownqol.fixes", features);
        if (features > 0) heading("rimtownqol.features", 0);
        return this;
    }

    private void heading(String text, int at) {
        list.addSmall(new StringWidget(310, 20, Component.translatable(text).withStyle(ChatFormatting.GOLD), font), null);
        Collections.rotate(list.children().subList(at, list.children().size()), 1);
    }
}
