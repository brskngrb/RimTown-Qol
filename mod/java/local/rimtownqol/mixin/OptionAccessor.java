package local.rimtownqol.mixin;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "com.pockyl.handson_vanilla.client.RecipeChoice$Option", remap = false)
public interface OptionAccessor {
    @Accessor(value = "recipe", remap = false) ResourceLocation hop$recipe();
    @Accessor(value = "output", remap = false) ItemStack hop$output();
}
