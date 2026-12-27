package local.townsfolkzhtw.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Empty: it only has these classes pass through Rewire. Written by gen.py. */
@Pseudo
@Mixin(remap = false, targets = {
        "com.eli.townsfolk.ModEvents",
        "com.eli.townsfolk.block.GravestoneBlock",
        "com.eli.townsfolk.block.MissionBoardBlock",
        "com.eli.townsfolk.component.ModComponents",
        "com.eli.townsfolk.entity.TownsfolkEntity",
        "com.eli.townsfolk.entity.ai.ArrestGoal",
        "com.eli.townsfolk.entity.ai.CrimeGoal",
        "com.eli.townsfolk.entity.ai.MerchantBuyGoal",
        "com.eli.townsfolk.entity.ai.PriestWorkGoal",
        "com.eli.townsfolk.item.ContractItem",
        "com.eli.townsfolk.item.EmblemItem",
        "com.eli.townsfolk.item.ModItems",
        "com.eli.townsfolk.item.TreeRibbonItem",
        "com.eli.townsfolk.item.VillageLedgerItem",
        "com.eli.townsfolk.network.ClaimVillagePayload",
        "com.eli.townsfolk.network.JusticePayload",
        "com.eli.townsfolk.network.LedgerPolicyPayload",
        "com.eli.townsfolk.network.MissionActionPayload",
        "com.eli.townsfolk.network.MissionDataPayload",
        "com.eli.townsfolk.network.RetinuePayload",
        "com.eli.townsfolk.network.TalkReplyPayload",
        "com.eli.townsfolk.network.VillageSettingsPayload",
        "com.eli.townsfolk.village.Funeral",
        "com.eli.townsfolk.village.LedgerReport",
        "com.eli.townsfolk.village.Missions",
        "com.eli.townsfolk.village.Village",
        "com.eli.townsfolk.village.VillageManager"
})
abstract class ShownMixin {}
