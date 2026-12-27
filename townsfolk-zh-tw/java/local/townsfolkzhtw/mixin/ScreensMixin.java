package local.townsfolkzhtw.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Empty: it only has these classes pass through Rewire. Written by gen.py. */
@Pseudo
@Mixin(remap = false, targets = {
        "com.eli.townsfolk.client.screen.LedgerScreen",
        "com.eli.townsfolk.client.screen.MayorScreen",
        "com.eli.townsfolk.client.screen.MissionBoardScreen",
        "com.eli.townsfolk.client.screen.TownsfolkInfoScreen"
})
abstract class ScreensMixin {}
