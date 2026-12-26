package local.rimtownqol.hemo;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;

/** Read-only view of YSM's animated bones. Names come from the generated {@link YsmNames}. */
final class YsmBridge {
    private static MethodHandle skinPlayer, skinTexture;
    /** Players whose model wears something else than its own texture, such as their skin. */
    private static final Map<Player, String> WORN = new WeakHashMap<>();
    private static MethodHandle find, texture, state, armRenderer, name;
    private static Field armModel;
    private static final MethodHandle[] FLOATS = new MethodHandle[12];
    private static final List<Field> CHAINS = new ArrayList<>();
    private static final Map<Object, Map<String, Object[]>> RIGS = new WeakHashMap<>();

    /** Ancestors in standard YSM models, outermost first; used only for bones YSM lists no chain for (legs). */
    private static final List<String> TRUNK = List.of("GuiRoot", "RootAll", "MRoot", "AllRoot", "Player_Size", "Root", "CarRoot",
            "PlaneRoot", "MAllBody", "MAllbody", "AllBody");

    static void init() throws Exception {
        Class<?> player = type(YsmNames.PLAYER), geo = type(YsmNames.GEO), animated = type(YsmNames.STATE);
        Class<?> bone = type(YsmNames.BONE), renderers = type(YsmNames.RENDERERS), arm = type(YsmNames.ARM);
        find = method(player, YsmNames.FIND, Optional.class, Player.class);
        texture = method(geo, YsmNames.TEXTURE, ResourceLocation.class);
        state = method(geo, YsmNames.GET_STATE, animated);
        armRenderer = method(renderers, YsmNames.GET_ARM, arm);
        armModel = arm.getDeclaredField(YsmNames.ARM_MODEL);
        armModel.setAccessible(true);
        Class<?> skin = type(YsmNames.SKIN_EVENT);
        skinPlayer = method(skin, YsmNames.SKIN_PLAYER, Player.class);
        skinTexture = method(skin, YsmNames.SKIN_TEXTURE, ResourceLocation.class);
        listen(skin.asSubclass(Event.class));
        name = method(bone, YsmNames.BONE_NAME, String.class);
        for (int i = 0; i < 12; i++) FLOATS[i] = method(bone, YsmNames.BONE_FLOATS[i], float.class);
        for (Field f : animated.getDeclaredFields()) {
            if (f.getType() == List.class) {
                f.setAccessible(true);
                CHAINS.add(f);
            }
        }
    }

    private static <E extends Event> void listen(Class<E> skin) {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, skin, e -> {
            try {
                Player player = (Player) skinPlayer.invoke(e);
                ResourceLocation worn = (ResourceLocation) skinTexture.invoke(e);
                if (worn == null) WORN.remove(player); else WORN.put(player, worn.toString());
            } catch (Throwable t) {
                HemoYsm.fail("could not tell which texture is worn", t);
            }
        });
    }

    static String worn(Player player, String own) {
        return WORN.getOrDefault(player, own);
    }

    private static Class<?> type(String name) throws ClassNotFoundException {
        // Do not initialise: we run before YSM has set itself up.
        return Class.forName(name, false, YsmBridge.class.getClassLoader());
    }

    private static MethodHandle method(Class<?> owner, String name, Class<?> returns, Class<?>... args) throws Exception {
        // Obfuscation overloads by return type too, so getMethod is not enough.
        for (Method m : owner.getDeclaredMethods()) {
            if (m.getName().equals(name) && m.getReturnType() == returns && Arrays.equals(m.getParameterTypes(), args)) {
                m.setAccessible(true);
                return MethodHandles.lookup().unreflect(m);
            }
        }
        throw new NoSuchMethodException(owner.getName() + "." + name);
    }

    static Object model(Player player) throws Throwable {
        return ((Optional<?>) find.invoke(player)).orElse(null);
    }

    static ResourceLocation texture(Object model) throws Throwable {
        return (ResourceLocation) texture.invoke(model);
    }

    /** Bone name to its chain, root first, ending in the bone itself. */
    static Map<String, Object[]> rig(Object model, HumanoidArm arm) throws Throwable {
        Object owner = arm == null ? model : armModel.get(armRenderer.invoke());
        Object animated = owner == null ? null : state.invoke(owner);
        if (animated == null) return Map.of();
        Map<String, Object[]> rig = RIGS.get(animated);
        if (rig == null) RIGS.put(animated, rig = build(animated));
        return rig;
    }

    private static Map<String, Object[]> build(Object animated) throws Throwable {
        Map<String, Object[]> rig = new HashMap<>();
        for (Field f : CHAINS) collect((List<?>) f.get(animated), rig);
        Map<String, Object> all = new HashMap<>();
        for (Object b : ((Map<?, ?>) boneMap(animated)).values()) all.put((String) name.invoke(b), b);

        Object[] trunk = rig.get("AllBody");
        List<Object> base = new ArrayList<>();
        if (trunk != null) base.addAll(Arrays.asList(trunk));
        else for (String n : TRUNK) if (all.containsKey(n)) base.add(all.get(n));
        chain(rig, all, base, "MUpBody", "UpBody", "MUpperBody", "UpperBody", "AllHead", "MHead", "Head");
        for (String s : new String[] {"Left", "Right"}) {
            chain(rig, all, base, "MUpBody", "UpBody", "MUpperBody", "UpperBody", "Arm", s + "Arm_size", s + "Arm_length", s + "Arm", s + "ForeArm");
            chain(rig, all, base, "MDownBody", "DownBody", "DownBody2", "Leg", "Legs", s + "Leg_size", s + "Leg_length", s + "Leg", s + "LowerLeg");
        }
        HemoYsm.LOG.info("YSM model: {} bones, usable limbs {}", all.size(), YsmFit.LIMB_BONES.stream().filter(rig::containsKey).toList());
        return rig;
    }

    private static Object boneMap(Object animated) throws Exception {
        for (Field f : animated.getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return f.get(animated);
            }
        }
        throw new NoSuchFieldException("bone map");
    }

    private static void collect(List<?> list, Map<String, Object[]> rig) throws Throwable {
        if (list == null || list.isEmpty()) return;
        if (list.getFirst() instanceof List<?>) {
            for (Object inner : list) collect((List<?>) inner, rig);
            return;
        }
        Object[] bones = list.toArray();
        List<String> names = new ArrayList<>();
        for (Object b : bones) names.add((String) name.invoke(b));
        // Some lists are plain groups of bones; only ones that run down the trunk are parent chains.
        int body = names.indexOf("AllBody"), upper = names.indexOf("UpBody");
        if (body < 0 || upper < body) return;
        for (int i = 0; i < bones.length; i++) rig.putIfAbsent(names.get(i), Arrays.copyOf(bones, i + 1));
    }

    private static void chain(Map<String, Object[]> rig, Map<String, Object> all, List<Object> base, String... names) {
        List<Object> path = new ArrayList<>(base);
        for (String n : names) {
            Object[] known = rig.get(n);
            if (known != null) {
                path = new ArrayList<>(Arrays.asList(known));
            } else if (all.containsKey(n)) {
                path.add(all.get(n));
                rig.put(n, path.toArray());
            }
        }
    }

    static float get(Object bone, int i) throws Throwable {
        return (float) FLOATS[i].invoke(bone);
    }

    /** Same order as YSM: offset, to pivot, rotate ZYX, scale, back from pivot. */
    static void apply(Matrix4f m, Object[] chain) throws Throwable {
        for (Object b : chain) {
            float px = get(b, 9) / 16f, py = get(b, 10) / 16f, pz = get(b, 11) / 16f;
            m.translate(-get(b, 3) / 16f + px, get(b, 4) / 16f + py, get(b, 5) / 16f + pz);
            m.rotateZYX(get(b, 2), get(b, 1), get(b, 0));
            m.scale(get(b, 6), get(b, 7), get(b, 8));
            m.translate(-px, -py, -pz);
        }
    }
}
