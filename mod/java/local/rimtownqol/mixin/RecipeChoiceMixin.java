package local.rimtownqol.mixin;

import com.pockyl.diegesis.api.client.StationBehavior;
import com.pockyl.diegesis.api.client.StationView;
import java.util.ArrayList;
import java.util.List;
import local.rimtownqol.polymorph.ChoiceTray;
import local.rimtownqol.polymorph.HandsOnPolymorph;
import local.rimtownqol.polymorph.Tray;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Shows the choice as a button with a tray in place of up to four loose items. Matching and sending stay Hands-On Vanilla's. */
@Pseudo
@Mixin(targets = "com.pockyl.handson_vanilla.client.RecipeChoice", remap = false)
abstract class RecipeChoiceMixin implements ChoiceTray {
    @Shadow(remap = false) private static List<float[]> shownPoints;
    @Shadow(remap = false) @Final private ResourceLocation[] recipes;
    @Unique private Tray hop$tray;

    @Override
    public Tray hop$tray() {
        if (hop$tray == null) hop$tray = new Tray(this::hop$choose);
        return hop$tray;
    }

    @Unique
    private void hop$choose(StationView view, StationBehavior station, ResourceLocation recipe) {
        recipes[0] = recipe;
        try { station.onItemClick(view, "choice_0", ItemStack.EMPTY, 0, false); } finally { recipes[0] = null; }
    }

    @Inject(method = "show", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void hop$show(StationView view, List<?> matches, ItemStack current, CallbackInfo ci) {
        Tray tray = hop$tray();
        if (!tray.usable()) return;
        List<Tray.Option> options = new ArrayList<>();
        for (Object o : matches) {
            if (!(o instanceof OptionAccessor a)) { HandsOnPolymorph.LOG.error("Unknown Hands-On Vanilla recipe choice {}", o); return; }
            options.add(new Tray.Option(a.hop$recipe(), a.hop$output()));
        }
        List<float[]> points = tray.show(options, current);
        shownPoints = points == null ? List.of() : points;
        ci.cancel();
    }

    @Inject(method = "clear", at = @At("HEAD"), remap = false, require = 0)
    private void hop$clear(StationView view, CallbackInfo ci) {
        Tray tray = hop$tray();
        if (Tray.active() == tray) { shownPoints = List.of(); tray.clear(); }
    }
}
