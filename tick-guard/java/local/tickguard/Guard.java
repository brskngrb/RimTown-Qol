package local.tickguard;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.CrashReport;
import net.minecraft.ReportType;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.TickingBlockEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Decides what happens to an error caught inside the server tick. */
public final class Guard {
    private static final Logger LOG = LoggerFactory.getLogger("TickGuard");
    private static final long MINUTE = 60_000L;
    private static final int MOST_FILES = 50, MOST_KINDS = 512;

    /** A block entity: the block at the place may be replaced by another kind. */
    private record Spot(ResourceKey<Level> world, BlockPos pos, String type) {}
    private static final class Count { int n; long first, logged; }
    private static final class Paused { String name; ResourceKey<Level> world; }
    /** The error went on for too long: nothing may catch it any more. */
    private static final class GaveUp extends RuntimeException { GaveUp(String m, Throwable t) { super(m, t); } }

    private static MinecraftServer server;
    private static final Map<Object, Paused> PAUSED = new LinkedHashMap<>();
    private static final Map<Object, Count> FAILS = new HashMap<>();
    private static final Map<String, Count> KINDS = new HashMap<>();
    private static final Map<Object, Integer> IN_A_ROW = new HashMap<>();
    private static int files;

    private Guard() {}

    static synchronized void start(MinecraftServer s) { server = s; PAUSED.clear(); FAILS.clear(); KINDS.clear(); IN_A_ROW.clear(); files = 0; }

    @SuppressWarnings("unchecked") private static <T extends Throwable> RuntimeException sneak(Throwable t) throws T { throw (T) t; }

    /** Errors after which going on would only do harm. A stack overflow is over once it is caught. */
    static boolean fatal(Throwable t) {
        for (int i = 0; t != null && i < 32; i++, t = t.getCause()) if (t instanceof GaveUp || t instanceof ThreadDeath || t instanceof VirtualMachineError && !(t instanceof StackOverflowError)) return true;
        return false;
    }

    private static void check(Throwable t) { if (!Config.ENABLED.get() || fatal(t)) throw sneak(t); }

    /** One step of the tick failed; the rest of the tick goes on. */
    public static void caught(String step, Object what, Throwable t) { check(t); report(step, text(what), t); }

    public static void caught(String step, Level level, BlockPos pos, Throwable t) { check(t); report(step, place(level, pos), t); }

    // ---- entities and block entities: paused when they keep failing

    public static boolean paused(Entity e) {
        if (PAUSED.isEmpty() || !PAUSED.containsKey(e.getUUID())) return false;
        if (e.isVehicle()) e.ejectPassengers();
        return true;
    }

    public static void failed(Entity e, Throwable t) {
        check(t);
        String name = text(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType())) + " " + place(e.level(), e.blockPosition());
        report("Ticking entity", name, t);
        if (!often(e.getUUID())) return;
        if (e instanceof ServerPlayer p) {
            LOG.error("Disconnecting player {}: their tick keeps failing", p.getScoreboardName());
            try { p.connection.disconnect(Component.literal("你的角色在伺服器上持續出錯，請重新連線。若一直發生請通知服主。")); } catch (Throwable x) { check(x); LOG.error("Could not disconnect", x); }
            return;
        }
        pause(e.getUUID(), name, e.level());
        try { e.ejectPassengers(); } catch (Throwable x) { check(x); LOG.error("Could not eject passengers", x); }
    }

    private static Object spot(Level l, BlockPos pos, String type) { return new Spot(l.dimension(), pos.immutable(), type); }

    public static boolean paused(Level l, BlockPos pos, String type) { return !PAUSED.isEmpty() && pos != null && PAUSED.containsKey(spot(l, pos, type)); }

    public static void failed(Level l, BlockPos pos, String type, Throwable t) {
        check(t);
        String name = type + " " + place(l, pos);
        report("Ticking block entity", name, t);
        if (pos == null) return;
        Object key = spot(l, pos, type);
        if (often(key)) pause(key, name, l);
    }

    public static boolean paused(Level l, TickingBlockEntity b) { return !PAUSED.isEmpty() && paused(l, b.getPos(), b.getType()); }

    public static void failed(Level l, TickingBlockEntity b, Throwable t) { failed(l, b.getPos(), b.getType(), t); }

    /** Runs onLoad of new block entities one by one; an error would otherwise come back every tick. */
    public static void loaded(Level l, BlockEntity b, Throwable t) { check(t); report("Loading block entity", text(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(b.getType())) + " " + place(l, b.getBlockPos()), t); }

    private static synchronized boolean often(Object key) {
        long now = Util.getMillis(); Count c = FAILS.computeIfAbsent(key, k -> new Count());
        if (now - c.first > MINUTE) { c.first = now; c.n = 0; }
        if (++c.n < Config.FREEZE_AFTER.get()) { if (FAILS.size() > 4096) FAILS.values().removeIf(x -> now - x.first > MINUTE); return false; }
        FAILS.remove(key); return true;
    }

    private static synchronized void pause(Object key, String name, Level l) {
        Paused p = new Paused(); p.name = name; p.world = l.dimension(); PAUSED.put(key, p);
        LOG.error("Paused {}: it keeps failing. See /tickguard list", name);
        tell("已暫停持續出錯的 " + name + "，其他部分照常運作。/tickguard list 可查看");
    }

    // ---- whole worlds and the whole tick: give up when nothing works any more

    public static void worked(Object part) { if (!IN_A_ROW.isEmpty()) IN_A_ROW.remove(part); }

    public static void broke(String step, Object part, Throwable t) {
        check(t);
        int n = IN_A_ROW.merge(part, 1, Integer::sum), most = Config.GIVE_UP_AFTER.get();
        if (most > 0 && n >= most) throw new GaveUp("TickGuard: \"" + step + "\" of " + part + " failed " + n + " ticks in a row, stopping the server", t);
        report(step, text(part), t);
    }

    // ---- reports

    private static String text(Object o) { try { return String.valueOf(o); } catch (Throwable t) { check(t); return o.getClass().getName(); } }
    private static String place(Level l, BlockPos p) { return (l == null ? "?" : l.dimension().location()) + (p == null ? "" : " " + p.getX() + " " + p.getY() + " " + p.getZ()); }

    static String kind(String step, Throwable t) {
        for (int i = 0; t.getCause() != null && i < 32; i++) t = t.getCause();
        var s = new StringBuilder(step).append('|').append(t.getClass().getName()); var f = t.getStackTrace();
        for (int i = 0; i < Math.min(3, f.length); i++) s.append('|').append(f[i].getClassName()).append('.').append(f[i].getMethodName()).append(':').append(f[i].getLineNumber());
        return s.toString();
    }

    private static synchronized void report(String step, String what, Throwable t) {
        long now = Util.getMillis();
        if (KINDS.size() > MOST_KINDS) KINDS.clear();
        Count c = KINDS.computeIfAbsent(kind(step, t), k -> new Count());
        if (++c.n > 1) { if (now - c.logged >= MINUTE) { c.logged = now; LOG.error("{} still fails ({} times so far), last: {}", step, c.n, what); } return; }
        c.logged = now;
        LOG.error("Caught an error that would have stopped the server. {}: {}", step, what, t);
        String file = null;
        if (server != null && files < MOST_FILES) try {
            CrashReport r = t instanceof ReportedException x ? x.getReport() : CrashReport.forThrowable(t, step);
            r.addCategory("TickGuard").setDetail("Caught at", step).setDetail("Object", what).setDetail("Note", "The server kept running");
            server.fillSystemReport(r.getSystemReport());
            var path = server.getServerDirectory().resolve("crash-reports").resolve("tickguard-" + Util.getFilenameFormattedDateTime() + "-" + ++files + ".txt");
            if (r.saveToFile(path, ReportType.CRASH)) { file = path.getFileName().toString(); LOG.error("Report saved to {}", path.toAbsolutePath()); }
        } catch (Throwable x) { check(x); LOG.error("Could not save a report", x); }
        tell("攔下一個會讓伺服器關閉的錯誤：" + what + (file == null ? "" : "（crash-reports/" + file + "）"));
    }

    private static void tell(String s) {
        if (server == null || !Config.TELL_OPS.get()) return;
        try { for (ServerPlayer p : new ArrayList<>(server.getPlayerList().getPlayers())) if (p.hasPermissions(3)) p.sendSystemMessage(Component.literal("[TickGuard] " + s)); } catch (Throwable t) { check(t); LOG.error("Could not tell the operators", t); }
    }

    // ---- commands

    static synchronized String list() {
        int all = KINDS.values().stream().mapToInt(c -> c.n).sum();
        var s = new StringBuilder("攔下 " + all + " 次錯誤，共 " + KINDS.size() + " 種；暫停中 " + PAUSED.size() + " 個"); int i = 0;
        for (Paused p : PAUSED.values()) { if (++i > 20) { s.append("\n…"); break; } s.append("\n").append(i).append(". ").append(p.name); }
        return s.toString();
    }

    static synchronized int retry() { int n = PAUSED.size(); PAUSED.clear(); FAILS.clear(); return n; }

    static synchronized String remove(int number) {
        List<Object> keys = new ArrayList<>(PAUSED.keySet());
        if (number > keys.size()) return "沒有這個編號，請先用 /tickguard list";
        Object key = keys.get(number - 1); Paused p = PAUSED.get(key);
        if (!(key instanceof UUID id)) return "這是方塊，請直接到該位置拆除：" + p.name;
        ServerLevel l = server.getLevel(p.world); Entity e = l == null ? null : l.getEntity(id);
        if (e == null) return "目前沒有載入，請先靠近該位置：" + p.name;
        e.discard(); PAUSED.remove(key); return "已移除 " + p.name;
    }
}
