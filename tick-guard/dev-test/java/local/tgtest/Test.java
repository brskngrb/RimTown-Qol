package local.tgtest;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.*;
import net.neoforged.neoforge.registries.*;

/** Breaks a server on purpose. -Dtg.case = entity | all | giveup | oom */
@Mod("tgtest")
public final class Test {
    static final String CASE = System.getProperty("tg.case", "all");
    static class Bad extends Block {
        Bad() { super(BlockBehaviour.Properties.of().randomTicks()); }
        @Override protected void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) { throw new IllegalStateException("scheduled"); }
        @Override protected void randomTick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) { throw new IllegalStateException("random"); }
        @Override protected boolean triggerEvent(BlockState s, Level l, BlockPos p, int a, int b) { throw new IllegalStateException("world"); }
    }
    static class BadPig extends Pig {
        final boolean despawn; int tries;
        BadPig(Level l, boolean d) { super(EntityType.PIG, l); despawn = d; setPersistenceRequired(); }
        @Override public void tick() { tries++; if (!despawn) throw new NullPointerException("entity"); super.tick(); }
        @Override public void checkDespawn() { if (despawn) { tries++; throw new IllegalStateException("despawn"); } }
    }
    static DeferredHolder<Block, Bad> BAD;
    int tick, beTries, partTries, eventTicks; Pig good, vehicle; BadPig bad, rider, despawn; BlockPos at; boolean task;
    static void log(String s) { System.out.println("[TGTEST] " + s); }
    static int deep(int n) { return deep(n + 1) + 1; }

    public Test(IEventBus bus) {
        var r = DeferredRegister.create(Registries.BLOCK, "tgtest"); BAD = r.register("bad", Bad::new); r.register(bus);
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Pre e) -> { step(e.getServer()); if (CASE.equals("oom") && tick == 60) throw new OutOfMemoryError("pretend"); if (CASE.equals("all") && tick == 70) throw new IllegalStateException("server event"); });
        NeoForge.EVENT_BUS.addListener((LevelTickEvent.Post e) -> { if (CASE.equals("all") && tick == 72 && e.getLevel() instanceof ServerLevel) { eventTicks++; throw new IllegalStateException("level event"); } });
    }

    <T extends Entity> T put(T e, double x) { e.moveTo(at.getX() + x, at.getY(), at.getZ() + .5, 0, 0); e.level().addFreshEntity(e); return e; }

    void step(MinecraftServer s) {
        ServerLevel l = s.overworld(); tick++;
        if (tick == 40) {
            log("case " + CASE + " guard=" + ModList.get().isLoaded("tickguard") + " mods=" + ModList.get().size());
            at = l.getSharedSpawnPos(); at = l.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, at); l.setChunkForced(at.getX() >> 4, at.getZ() >> 4, true);
        }
        if (tick == 60 && CASE.equals("entity")) put(new BadPig(l, false), .5);
        if (tick >= 60 && CASE.equals("giveup")) { if (tick == 60) l.setBlockAndUpdate(at.above(3), BAD.get().defaultBlockState()); l.blockEvent(at.above(3), BAD.get(), 0, 0); if (tick % 50 == 0) log("still running, tick " + tick); }
        if (CASE.equals("all")) all(s, l);
        if (tick == 400) { log("REACHED THE END"); s.halt(false); }
    }

    void all(MinecraftServer s, ServerLevel l) {
        if (tick == 60) {
            good = put(new Pig(EntityType.PIG, l), .5); good.setPersistenceRequired(); bad = put(new BadPig(l, false), 1.5); despawn = put(new BadPig(l, true), 2.5);
            vehicle = put(new Pig(EntityType.PIG, l), 3.5); vehicle.setPersistenceRequired(); rider = put(new BadPig(l, false), 3.5); log("riding " + rider.startRiding(vehicle, true));
            l.addBlockEntityTicker(new TickingBlockEntity() {
                public void tick() { beTries++; throw new NoSuchMethodError("block entity"); } public boolean isRemoved() { return false; } public BlockPos getPos() { return at; } public String getType() { return "tgtest:bad"; } });
            var chest = new ChestBlockEntity(at.above(5), Blocks.CHEST.defaultBlockState()) { @Override public void onLoad() { throw new IllegalStateException("load"); } }; chest.setLevel(l); l.addFreshBlockEntities(List.of(chest));
            s.addTickable(() -> { if (partTries++ < 5) deep(0); });
            s.tell(new TickTask(0, () -> { task = true; throw new NoClassDefFoundError("task"); }));
        }
        if (tick == 65) { l.setBlockAndUpdate(at.above(3), BAD.get().defaultBlockState()); l.scheduleTick(at.above(3), BAD.get(), 1); }
        if (tick == 75) l.blockEvent(at.above(3), BAD.get(), 0, 0);
        if (tick == 77) log("handling tick stuck: " + l.isHandlingTick());
        if (tick == 80) { l.getGameRules().getRule(GameRules.RULE_RANDOMTICKING).set(3000, s); }
        if (tick == 90) { l.tickChunk(l.getChunkAt(at), 60000); log("random ticks survived"); }
        if (tick == 200) { s.getCommands().performPrefixedCommand(s.createCommandSourceStack(), "tickguard list"); report(l, "before retry"); s.getCommands().performPrefixedCommand(s.createCommandSourceStack(), "tickguard retry"); }
        if (tick == 260) { report(l, "after retry"); s.getCommands().performPrefixedCommand(s.createCommandSourceStack(), "tickguard remove 1"); }
        if (tick == 300) { report(l, "after remove"); s.getCommands().performPrefixedCommand(s.createCommandSourceStack(), "tickguard list"); }
    }
    void report(ServerLevel l, String w) { log(w + ": good pig ticks " + good.tickCount + ", vehicle ticks " + vehicle.tickCount + " riders " + vehicle.getPassengers().size() + ", tries bad " + bad.tries + " rider " + rider.tries + " despawn " + despawn.tries + " blockentity " + beTries + " part " + partTries + " levelEvents " + eventTicks + " task " + task + " removed " + bad.isRemoved() + "/" + rider.isRemoved() + "/" + despawn.isRemoved()); }
}
