package local.rimtownqol.mixin;

import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Particle.class)
public interface ParticleStateAccessor {
    @Accessor("x") double rimtownqol$x();
    @Accessor("y") double rimtownqol$y();
    @Accessor("z") double rimtownqol$z();
    @Accessor("age") int rimtownqol$age();
    @Accessor("lifetime") int rimtownqol$lifetime();
}
