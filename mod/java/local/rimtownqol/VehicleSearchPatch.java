package local.rimtownqol;

import java.util.regex.Pattern;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** Has what SuperbWarfare added to ProjectileUtil search through VehicleHits. Loaded before the game, so this uses none of its classes. */
public final class VehicleSearchPatch {
    private static final Pattern ADDED = Pattern.compile("handler\\$\\w+\\$superbwarfare\\$getEntityHitResult");
    private static final String LEVEL = "net/minecraft/world/level/Level";
    private static final String SEARCH = "(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;";

    public void apply(ClassNode target) {
        for (MethodNode method : target.methods) {
            if (!ADDED.matcher(method.name).matches()) continue;
            for (AbstractInsnNode step : method.instructions) if (step instanceof MethodInsnNode call && isSearch(call)) redirect(call);
        }
    }

    private static boolean isSearch(MethodInsnNode call) {
        return call.getOpcode() == Opcodes.INVOKEVIRTUAL && call.owner.equals(LEVEL) && call.name.equals("getEntities") && call.desc.equals(SEARCH);
    }

    private static void redirect(MethodInsnNode call) {
        call.setOpcode(Opcodes.INVOKESTATIC);
        call.owner = "local/rimtownqol/VehicleHits";
        call.name = "search";
        call.desc = "(L" + LEVEL + ";" + SEARCH.substring(1);
    }
}
