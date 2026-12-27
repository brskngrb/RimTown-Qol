package local.rimtownqol.mixin;

import local.rimtownqol.Lingering;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/** Every particle that the game runs moves, ages, or counts its lifetime down (rain does that). */
@Pseudo
@Mixin(targets = "pigcart.particlerain.WindManager$Tracked", remap = false)
abstract class WindTrackedMixin implements Lingering {
    @Shadow(remap = false) @Final Particle particle;
    @Unique private double rimtownqol$x = Double.NaN, rimtownqol$y, rimtownqol$z;
    @Unique private int rimtownqol$age, rimtownqol$lifetime;

    @Override public boolean rimtownqol$unchanged() {
        ParticleStateAccessor now = (ParticleStateAccessor) particle;
        boolean same = now.rimtownqol$x() == rimtownqol$x && now.rimtownqol$y() == rimtownqol$y && now.rimtownqol$z() == rimtownqol$z
            && now.rimtownqol$age() == rimtownqol$age && now.rimtownqol$lifetime() == rimtownqol$lifetime;
        rimtownqol$x = now.rimtownqol$x();
        rimtownqol$y = now.rimtownqol$y();
        rimtownqol$z = now.rimtownqol$z();
        rimtownqol$age = now.rimtownqol$age();
        rimtownqol$lifetime = now.rimtownqol$lifetime();
        return same;
    }
}
