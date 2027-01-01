package local.rimtownqol;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/** Tells whether the calls and fields a mixin hooks into are in its target. Loaded before the game, so this uses none of its classes. */
public final class InjectionPoints {
    private InjectionPoints() {}

    /** False as well for a hook that names neither a call nor a field: whether that one fits is not known. */
    public static boolean allFound(ClassNode mixin, ClassNode target) {
        return mixin.methods.stream().flatMap(InjectionPoints::annotations).map(InjectionPoints::values)
            .filter(hook -> hook.containsKey("method") && hook.containsKey("at"))
            .allMatch(hook -> list(hook.get("at")).stream().anyMatch(at -> isIn(target, list(hook.get("method")), at)));
    }

    private static boolean isIn(ClassNode target, List<?> methods, Object at) {
        return values((AnnotationNode) at).get("target") instanceof String member && target.methods.stream()
            .filter(method -> methods.stream().anyMatch(wanted -> memberName((String) wanted).equals(method.name)))
            .flatMap(method -> Stream.of(method.instructions.toArray()))
            .anyMatch(step -> memberName(member).equals(usedName(step)));
    }

    private static String usedName(AbstractInsnNode step) {
        return step instanceof MethodInsnNode call ? call.name : step instanceof FieldInsnNode field ? field.name : null;
    }

    /** The name in "Lowner;name(arguments)result", "Lowner;name:type" or a part of these. */
    static String memberName(String selector) {
        String unowned = selector.replaceFirst("^L[^;(:]+;", "");
        return unowned.split("[(:]", 2)[0];
    }

    private static Stream<AnnotationNode> annotations(MethodNode method) {
        return Stream.of(method.visibleAnnotations, method.invisibleAnnotations).filter(Objects::nonNull).flatMap(List::stream);
    }

    private static Map<String, Object> values(AnnotationNode annotation) {
        Map<String, Object> values = new HashMap<>();
        if (annotation.values != null) for (int i = 0; i < annotation.values.size(); i += 2) values.put((String) annotation.values.get(i), annotation.values.get(i + 1));
        return values;
    }

    private static List<?> list(Object value) { return value instanceof List<?> several ? several : List.of(value); }
}
