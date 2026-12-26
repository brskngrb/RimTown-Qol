package local.rimtownqol.mixin;

import dev.emi.emi.screen.RecipeTab;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "dev.emi.emi.screen.RecipeScreen", remap = false)
public interface RecipeTabsAccessor {
    @Accessor(value = "tabs", remap = false) List<RecipeTab> rimtownqol$tabs();
    @Accessor(value = "tab", remap = false) int rimtownqol$tab();
    @Accessor(value = "tab", remap = false) void rimtownqol$tab(int tab);
    @Accessor(value = "page", remap = false) int rimtownqol$page();
    @Accessor(value = "tabPage", remap = false) int rimtownqol$tabPage();
    @Accessor(value = "tabPageSize", remap = false) int rimtownqol$tabPageSize();
    @Accessor(value = "tabOff", remap = false) int rimtownqol$tabOff();
    @Accessor(value = "x", remap = false) int rimtownqol$x();
    @Accessor(value = "y", remap = false) int rimtownqol$y();
}
