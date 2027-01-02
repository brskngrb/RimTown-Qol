package local.rimtownqol;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;

/** Lets the hooks of a mixin find nothing to hook into, which otherwise stops the game. Loaded before the game, so this uses none of its classes. */
public final class OptionalHooks {
    private static final String REQUIRED = "require";

    private OptionalHooks() {}

    public static void apply(ClassNode mixin) {
        mixin.methods.stream().flatMap(method -> Stream.of(method.visibleAnnotations, method.invisibleAnnotations))
            .filter(Objects::nonNull).flatMap(List::stream).forEach(OptionalHooks::relax);
    }

    /** MixinExtras puts some hooks inside an annotation of its own, even several deep. */
    private static void relax(AnnotationNode annotation) {
        if (annotation.values == null) return;
        if (annotation.values.contains("method")) set(annotation, REQUIRED, 0);
        for (Object value : annotation.values) if (value instanceof AnnotationNode inner) relax(inner);
    }

    private static void set(AnnotationNode annotation, String key, Object value) {
        for (int i = 0; i < annotation.values.size(); i += 2) {
            if (!annotation.values.get(i).equals(key)) continue;
            annotation.values.set(i + 1, value);
            return;
        }
        annotation.visit(key, value);
    }
}
