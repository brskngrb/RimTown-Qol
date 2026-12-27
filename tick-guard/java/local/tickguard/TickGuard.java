package local.tickguard;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

@Mod("tickguard")
public final class TickGuard {
    public TickGuard(ModContainer mod) {
        mod.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
        NeoForge.EVENT_BUS.addListener((ServerAboutToStartEvent e) -> Guard.start(e.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> Guard.start(null));
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> e.getDispatcher().register(Commands.literal("tickguard").requires(s -> s.hasPermission(3))
            .then(Commands.literal("list").executes(c -> { var l = Guard.list(); c.getSource().sendSuccess(() -> Component.literal(l), false); return 1; }))
            .then(Commands.literal("retry").executes(c -> { int n = Guard.retry(); c.getSource().sendSuccess(() -> Component.literal("已讓 " + n + " 個暫停的對象重新運作"), true); return n; }))
            .then(Commands.literal("remove").then(Commands.argument("number", IntegerArgumentType.integer(1)).executes(c -> { var r = Guard.remove(IntegerArgumentType.getInteger(c, "number")); c.getSource().sendSuccess(() -> Component.literal(r), true); return 1; })))));
    }
}
