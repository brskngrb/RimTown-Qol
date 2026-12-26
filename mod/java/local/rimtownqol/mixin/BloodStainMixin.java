package local.rimtownqol.mixin;

import breenihilation.hemodynamics.blood.BloodStainSnapshot;
import local.rimtownqol.NearStains;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "breenihilation.hemodynamics.client.world.BloodClientStain", remap = false)
abstract class BloodStainMixin implements NearStains.Spot {
    @Shadow BloodStainSnapshot snapshot;

    @Shadow abstract boolean moving();

    @Shadow abstract boolean drawn();

    @Override public Vec3 rimtownqol$place() { return moving() || drawn() ? null : snapshot.origin(); }
}
