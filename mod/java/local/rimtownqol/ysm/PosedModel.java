package local.rimtownqol.ysm;

import com.elfmcys.yesstevemodel.O0OOoooOOoOo0O00O0oOoo0O;
import com.elfmcys.yesstevemodel.ooOO0OoOoO0o0o00oO0oo00o;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;

/** Lays a weapon's stance and attacks over the animated bones of one player's model, each bone fading in and out. */
public final class PosedModel {
    private static final float DEG = (float) Math.PI / 180, FADE = .18F, COMBO = 1.2F;
    private java.lang.ref.WeakReference<Object> model = new java.lang.ref.WeakReference<>(null);
    private final Map<String, ooOO0OoOoO0o0o00oO0oo00o> bones = new HashMap<>();
    private final Map<ooOO0OoOoO0o0o00oO0oo00o, float[]> animated = new HashMap<>();
    /** The bones this moves: their angles now, how far they are taken from the animation, and the angles when the attack began. */
    private static final class Shown { float[] now; float weight; float[] began; }
    private final Map<String, Shown> shown = new HashMap<>();
    private HeldPoses.Weapon weapon;
    private HeldPoses.Clip attack;
    private float into, since;
    private int combo, swingTime;
    private boolean swinging;
    private long last;

    private static final Map<Object, PosedModel> ALL = new WeakHashMap<>();
    private static PosedModel drawn;

    /** Poses this player for the draw that follows. */
    public static void pose(O0OOoooOOoOo0O00O0oOoo0O<?> player) {
        restoreDrawn();
        var model = player.O00OOOo00Oo0OO0000oOo0oo();
        if (model == null || !(player.ooo00OoO00OOOO0oOooOo0Oo() instanceof LivingEntity entity)) return;
        drawn = ALL.computeIfAbsent(player, p -> new PosedModel());
        drawn.apply(model, model.OO000o0ooOooooOOOOO0Ooo0().values(), entity);
    }

    public static void restoreDrawn() {
        if (drawn != null) drawn.restore();
        drawn = null;
    }

    /** Gives the bones back as the animation left them; it goes on from there. */
    private void restore() {
        animated.forEach((bone, r) -> { bone.oOo0OO0O0o000OO0O000oo0o(r[0]); bone.oOoo00O0o0oO0o0oO00OO0O0(r[1]); bone.OO000o0ooOooooOOOOO0Ooo0(r[2]); });
        animated.clear();
    }

    private void apply(Object model, Iterable<ooOO0OoOoO0o0o00oO0oo00o> all, LivingEntity entity) {
        long now = System.nanoTime();
        float passed = Math.min((now - last) / 1e9F, .1F);
        last = now;
        if (model != this.model.get()) {
            this.model = new java.lang.ref.WeakReference<>(model);
            bones.clear(); animated.clear(); shown.clear(); attack = null;
            for (var bone : all) bones.put(bone.OOO0oooOOo00OOooo0OooOOo(), bone);
        }
        var held = HeldPoses.of(entity);
        if (held != weapon) { attack = null; combo = 0; weapon = held; }
        swing(entity, passed);
        Map<String, float[]> target = held == null ? Map.of() : attack != null ? during(held.hold(), entity.isCrouching()) : local.rimtownqol.Feature.WEAPON_POSES.on() ? held.hold() : Map.of();
        boolean left = HeldPoses.leftFree(entity);
        float look = Mth.lerp(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), entity.xRotO, entity.getXRot());
        float breath = Mth.sin(entity.tickCount * .09F) * 1.2F;
        target.forEach((name, angle) -> {
            if (!bones.containsKey(name) || !left && name.startsWith("Left")) return;
            float sway = attack == null && name.endsWith("tArm") ? breath : 0;
            float[] to = {angle[0] + sway + angle[3] * look, angle[1], angle[2]};
            var bone = shown.computeIfAbsent(name, n -> { var s = new Shown(); s.now = to.clone(); s.began = to.clone(); return s; });
            float follow = attack != null ? 1 : Math.min(1, passed / .09F);
            for (int i = 0; i < 3; i++) bone.now[i] += (to[i] - bone.now[i]) * follow;
        });
        shown.entrySet().removeIf(entry -> {
            var name = entry.getKey(); var s = entry.getValue(); var bone = bones.get(name);
            boolean wanted = target.containsKey(name) && (left || !name.startsWith("Left"));
            s.weight = Mth.clamp(s.weight + (wanted ? passed : -passed) / (attack != null ? FADE / 3 : FADE), 0, 1);
            if (s.weight == 0) return !wanted;
            float part = s.weight * s.weight * (3 - 2 * s.weight);
            var rest = bone.O0OO0O0o00o0o00oOoO0o0oO();
            float[] was = {bone.oOo0OO0O0o000OO0O000oo0o(), bone.oOoo00O0o0oO0o0oO00OO0O0(), bone.OO000o0ooOooooOOOOO0Ooo0()};
            animated.put(bone, was);
            bone.oOo0OO0O0o000OO0O000oo0o(HeldPoses.turn(was[0], rest.x - s.now[0] * DEG, part));
            bone.oOoo00O0o0oO0o0oO00OO0O0(HeldPoses.turn(was[1], rest.y - s.now[1] * DEG, part));
            bone.OO000o0ooOooooOOOOO0Ooo0(HeldPoses.turn(was[2], rest.z + s.now[2] * DEG, part));
            return false;
        });
    }

    /** Starts the weapon's next attack when the entity starts to swing it, and moves the current one on. */
    private void swing(LivingEntity entity, float passed) {
        boolean began = entity.swinging && entity.swingingArm != InteractionHand.OFF_HAND && (!swinging || entity.swingTime < swingTime);
        swinging = entity.swinging; swingTime = entity.swingTime;
        since += passed; into += passed;
        if (attack != null && into >= attack.seconds()) { attack = null; since = 0; }
        if (!began || weapon == null || !local.rimtownqol.Feature.WEAPON_ATTACKS.on() || weapon.attacks().isEmpty()) return;
        if (attack != null && into < attack.seconds() * .6F) return;
        combo = attack == null && since > COMBO ? 0 : combo + 1;
        attack = weapon.attacks().get(combo % weapon.attacks().size());
        into = 0;
        shown.values().forEach(s -> s.began = s.now.clone());
    }

    /** The angles at this moment of the attack, on the way from one key to the next and at last back to the stance. */
    private Map<String, float[]> during(Map<String, float[]> hold, boolean crouching) {
        float at = into / attack.seconds();
        HeldPoses.Key from = null, to = null;
        for (var key : attack.keys()) { if (key.at() > at) { to = key; break; } from = key; }
        float start = from == null ? 0 : from.at(), end = to == null ? 1 : to.at(), part = Mth.clamp((at - start) / (end - start), 0, 1);
        part = to != null && to.strike() ? 1 - (1 - part) * (1 - part) : part * part * (3 - 2 * part);
        Map<String, float[]> now = new HashMap<>();
        for (String name : attack.keys().get(0).bones().keySet()) {
            if (crouching && name.equals("UpBody")) continue;
            var s = shown.get(name);
            float[] a = from != null ? from.bones().get(name) : s != null ? s.began : hold.getOrDefault(name, STILL);
            float[] b = to != null ? to.bones().get(name) : hold.getOrDefault(name, STILL);
            now.put(name, new float[]{Mth.lerp(part, a[0], b[0]), Mth.lerp(part, a[1], b[1]), Mth.lerp(part, a[2], b[2]), 0});
        }
        hold.forEach(now::putIfAbsent);
        return now;
    }

    private static final float[] STILL = new float[4];
}
