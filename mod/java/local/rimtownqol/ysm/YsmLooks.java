package local.rimtownqol.ysm;

import com.elfmcys.yesstevemodel.O0OOoooOOoOo0O00O0oOoo0O;
import com.elfmcys.yesstevemodel.OoooO0OO0000O00oo0Oo00OO;
import com.elfmcys.yesstevemodel.ooOO0OoOoO0o0o00oO0oo00o;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mojang.logging.LogUtils;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.IntSupplier;
import local.rimtownqol.Feature;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Which model each player wears. The server only tells while that player is in sight, so it is written down, and what passes for that player in
 * a bottle can wear the same later, also when they are away. Models themselves come from the server as ever; without one it is the skin.
 */
public final class YsmLooks {
    /** What the server said of a player last. */
    public record Look(String model, String texture, boolean off) {}
    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("rimtownqol-ysm-looks.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Map<UUID, Look> LOOKS = new HashMap<>();
    /** The limbs each stand-in lacks, one bit for each, in Chromeware's order. */
    private static final Map<Object, IntSupplier> LOST = new WeakHashMap<>();
    private static final String[][] BONES = {{"LeftArm"}, {"RightArm"}, {"LeftHand", "LeftForeArm"}, {"RightHand", "RightForeArm"},
        {"LeftLeg"}, {"RightLeg"}, {"LeftFoot", "LeftLowerLeg"}, {"RightFoot", "RightLowerLeg"}};
    private static final float GONE = 1e-4F;
    private static int ticks;
    private static boolean started;

    public static void start() {
        started = true;
        if (Files.exists(FILE)) try (var in = Files.newBufferedReader(FILE)) {
            Map<String, Look> read = GSON.fromJson(in, new TypeToken<Map<String, Look>>() {}.getType());
            if (read != null) read.forEach((id, look) -> { if (look != null && look.model != null) LOOKS.put(UUID.fromString(id), look); });
        } catch (Exception e) { LogUtils.getLogger().warn("Cannot read {}", FILE, e); }
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> { if (++ticks % 20 == 0 && Feature.BOTTLED_YSM.on()) note(); });
    }

    private static void note() {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        boolean changed = false;
        for (Player player : level.players()) {
            var worn = OoooO0OO0000O00oo0Oo00OO.oOoo00O0o0oO0o0oO00OO0O0(player).orElse(null);
            // Told by the server, and the model has arrived: until then YSM shows another in its place.
            if (worn == null || !worn.OoO0ooo0Ooo0Oo0oooo00ooo() || !worn.OOO0oooOOo00OOooo0OooOOo()) continue;
            var look = new Look(worn.O000OOo000oOOo0OO0oo0o0O(), worn.oO0o0O0OoOOooooOo00O0o0o(), worn.ooOoO0OOO0oOo0Oo00oo000o());
            if (look.model != null && !look.equals(LOOKS.put(player.getUUID(), look))) changed = true;
        }
        if (changed) save();
    }

    private static void save() {
        var all = new TreeMap<String, Look>();
        LOOKS.forEach((id, look) -> all.put(id.toString(), look));
        try {
            Path fresh = FILE.resolveSibling(FILE.getFileName() + ".tmp");
            Files.writeString(fresh, GSON.toJson(all));
            Files.move(fresh, FILE, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) { LogUtils.getLogger().warn("Cannot write {}", FILE, e); }
    }

    /** Puts the player's model on their stand-in, or leaves the skin: when it is not known, not here yet, or they wear none. */
    public static void dress(Player stand, IntSupplier lost) {
        if (!started) return;
        var look = LOOKS.get(stand.getGameProfile().getId());
        var worn = look == null ? null : OoooO0OO0000O00oo0Oo00OO.oOoo00O0o0oO0o0oO00OO0O0(stand).orElse(null);
        if (worn == null) return;
        boolean model = Feature.BOTTLED_YSM.on() && !look.off;
        if (model && !(look.model.equals(worn.O000OOo000oOOo0OO0oo0o0O()) && worn.OOO0oooOOo00OOooo0OooOOo()))
            worn.oOo0OO0O0o000OO0O000oo0o(look.model, look.texture);
        worn.oOoo00O0o0oO0o0oO00OO0O0(!(model && worn.OOO0oooOOo00OOooo0OooOOo()));
        LOST.put(worn, lost);
    }

    /** Takes the lost limbs off a stand-in about to be drawn; animating it has just put them back. */
    public static void cut(O0OOoooOOoOo0O00O0oOoo0O<?> worn) {
        var lost = LOST.get(worn);
        int limbs = lost == null ? 0 : lost.getAsInt();
        var model = limbs == 0 ? null : worn.O00OOOo00Oo0OO0000oOo0oo();
        if (model == null) return;
        Map<String, ooOO0OoOoO0o0o00oO0oo00o> bones = new HashMap<>();
        for (var bone : model.OO000o0ooOooooOOOOO0Ooo0().values()) bones.put(bone.OOO0oooOOo00OOooo0OooOOo(), bone);
        for (int i = 0; i < BONES.length; i++) {
            if ((limbs & 1 << i) == 0) continue;
            for (String name : BONES[i]) {
                var bone = bones.get(name);
                if (bone == null) continue;
                bone.OoooO0OO0000O00oo0Oo00OO(GONE); bone.oOOO00ooO0oOOoOOo0OoOOOo(GONE); bone.ooOooOO0oO00o00o0o0oOOoO(GONE);
                break;
            }
        }
    }

    private YsmLooks() {}
}
