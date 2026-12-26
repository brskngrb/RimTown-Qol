package local.rimtownqol.ysmmixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Yes Steve Model knows TaCZ's own kinds of gun only and holds the rest like rifles; Kuva Lich's pistols are pistols. */
@Pseudo
@Mixin(targets = "com.elfmcys.yesstevemodel.O0o0ooOoo00o0000OO0Oo0oo", remap = false)
abstract class GunKindMixin {
    @ModifyVariable(method = "oOo0OO0O0o000OO0O000oo0o(Ljava/lang/String;Lcom/tacz/guns/api/item/GunTabType;)Z", at = @At("HEAD"), argsOnly = true, remap = false)
    private static String rimtownqol$pistol(String kind) { return kind.equals("kuva_pistol") ? "pistol" : kind; }
}
