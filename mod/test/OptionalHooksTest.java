import java.util.List;
import local.rimtownqol.OptionalHooks;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

public class OptionalHooksTest {
    static AnnotationNode annotation(Object... values) {
        AnnotationNode a = new AnnotationNode("Lsome/Annotation;");
        for (int i = 0; i < values.length; i += 2) a.visit((String) values[i], values[i + 1]);
        return a;
    }
    static ClassNode mixin(AnnotationNode... annotations) {
        MethodNode handler = new MethodNode(Opcodes.ACC_PRIVATE, "handler", "(J)J", null, null);
        handler.visibleAnnotations = List.of(annotations);
        ClassNode mixin = new ClassNode();
        mixin.methods.add(handler);
        mixin.methods.add(new MethodNode(Opcodes.ACC_PRIVATE, "plain", "()V", null, null));
        return mixin;
    }
    static void same(Object got, Object want) { if (!got.equals(want)) throw new AssertionError(got + " is not " + want); }
    public static void main(String[] a) {
        AnnotationNode plain = annotation("method", "update"), strict = annotation("require", 1, "method", "update"),
            inner = annotation("method", "update"), wrapped = annotation("original", annotation("original", inner)),
            other = annotation("value", "x"), empty = new AnnotationNode("Lsome/Marker;");
        ClassNode mixin = mixin(plain, strict, wrapped, other, empty);
        OptionalHooks.apply(mixin);
        OptionalHooks.apply(mixin);
        same(plain.values, List.of("method", "update", "require", 0));
        same(strict.values, List.of("require", 0, "method", "update"));
        same(inner.values, List.of("method", "update", "require", 0));
        same(other.values, List.of("value", "x"));
        System.out.println("optional hook checks OK");
    }
}
