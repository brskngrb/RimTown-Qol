package local.rimtownqol.ysm;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import local.rimtownqol.Feature;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

/**
 * How Yes Steve Model players hold and swing certain weapons, from assets/rimtownqol/held_poses.json: a stance for each weapon
 * and attacks for each kind, in the degrees of Blockbench animations. A stance's fourth number is how much the bone follows
 * the look up and down. They only touch the bones every model has, so any model can use them.
 */
public final class HeldPoses {
    private static final ResourceLocation FILE = ResourceLocation.fromNamespaceAndPath("rimtownqol", "held_poses.json");
    private static volatile Map<ResourceLocation, Weapon> weapons = Map.of();

    public static void start(IEventBus bus) {
        bus.addListener((RegisterClientReloadListenersEvent e) -> e.registerReloadListener((ResourceManagerReloadListener) manager -> {
            try (Reader in = manager.openAsReader(FILE)) { load(in); }
            catch (Exception x) { weapons = Map.of(); LogUtils.getLogger().error("Cannot read {}", FILE, x); }
        }));
    }

    /** One moment of an attack: when (0 to 1), whether it arrives fast, and the bones it moves. */
    record Key(float at, boolean strike, Map<String, float[]> bones) {}
    record Clip(float seconds, List<Key> keys) {}
    record Weapon(Map<String, float[]> hold, List<Clip> attacks) {}

    public static void load(Reader in) {
        JsonObject root = JsonParser.parseReader(in).getAsJsonObject();
        Map<String, List<Clip>> attacks = new HashMap<>();
        for (var kind : root.getAsJsonObject("attacks").entrySet()) {
            List<Clip> clips = new ArrayList<>();
            for (var c : kind.getValue().getAsJsonArray()) {
                List<Key> keys = new ArrayList<>();
                for (var k : c.getAsJsonObject().getAsJsonArray("keys")) {
                    var key = k.getAsJsonObject();
                    keys.add(new Key(key.get("t").getAsFloat(), key.has("ease"), bones(key)));
                }
                clips.add(new Clip(c.getAsJsonObject().get("length").getAsFloat(), keys));
            }
            attacks.put(kind.getKey(), clips);
        }
        Map<ResourceLocation, Weapon> all = new HashMap<>();
        for (var entry : root.getAsJsonObject("weapons").entrySet()) {
            var w = entry.getValue().getAsJsonObject();
            all.put(ResourceLocation.parse(entry.getKey()), new Weapon(bones(w.getAsJsonObject("hold")), w.has("attack") ? attacks.getOrDefault(w.get("attack").getAsString(), List.of()) : List.of()));
        }
        weapons = all;
    }

    private static Map<String, float[]> bones(JsonObject json) {
        Map<String, float[]> bones = new HashMap<>();
        for (var bone : json.entrySet()) {
            if (!(bone.getValue() instanceof JsonArray a)) continue;
            bones.put(bone.getKey(), new float[]{a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat(), a.size() > 3 ? a.get(3).getAsFloat() : 0});
        }
        return bones;
    }

    /** What this entity holds, or null while its arms are busy with something else. */
    static Weapon of(LivingEntity entity) {
        if (weapons.isEmpty() || !Feature.WEAPON_POSES.on() && !Feature.WEAPON_ATTACKS.on()) return null;
        ItemStack held = entity.getMainHandItem();
        if (held.isEmpty()) return null;
        ResourceLocation id = ModList.get().isLoaded("tacz") ? GunPoses.gun(held) : null;
        var weapon = weapons.get(id != null ? id : BuiltInRegistries.ITEM.getKey(held.getItem()));
        if (weapon == null || entity.isUsingItem() || entity.onClimbable() || entity.isFallFlying() || entity.isSleeping()
            || entity.isDeadOrDying() || entity.getPose() == Pose.SWIMMING || entity.getPose() == Pose.SPIN_ATTACK) return null;
        if ((weapon.attacks.isEmpty() || !Feature.WEAPON_ATTACKS.on()) && entity.swinging || id != null && GunPoses.busy(entity)) return null;
        return weapon;
    }

    static boolean leftFree(LivingEntity entity) { return entity.getItemInHand(InteractionHand.OFF_HAND).isEmpty(); }

    /** An angle on the way from one to the other, the short way round. */
    static float turn(float from, float to, float part) {
        return from + part * (float) (Mth.positiveModulo(to - from + Math.PI, 2 * Math.PI) - Math.PI);
    }

    private HeldPoses() {}
}
