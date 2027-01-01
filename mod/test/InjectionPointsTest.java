import java.util.List;
import local.rimtownqol.InjectionPoints;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

public class InjectionPointsTest {
    static ClassNode mixin(Object method, String target) {
        AnnotationNode at = new AnnotationNode("Lorg/spongepowered/asm/mixin/injection/At;");
        at.visit("value", "INVOKE");
        if (target != null) at.visit("target", target);
        AnnotationNode hook = new AnnotationNode("Lsome/Hook;");
        hook.visit("method", method);
        hook.visit("at", List.of(at));
        MethodNode handler = new MethodNode(Opcodes.ACC_PRIVATE, "handler", "(J)J", null, null);
        handler.visibleAnnotations = List.of(hook);
        ClassNode mixin = new ClassNode();
        mixin.methods.add(handler);
        return mixin;
    }
    static void check(boolean got, boolean want) { if (got != want) throw new AssertionError("got " + got); }
    public static void main(String[] a) {
        MethodNode update = new MethodNode(Opcodes.ACC_PUBLIC, "update", "(Z)V", null, null);
        update.visitMethodInsn(Opcodes.INVOKESTATIC, "game/Clock", "now", "()J", false);
        update.visitFieldInsn(Opcodes.GETFIELD, "game/Runner", "last", "J");
        MethodNode other = new MethodNode(Opcodes.ACC_PUBLIC, "run", "()V", null, null);
        other.visitMethodInsn(Opcodes.INVOKESTATIC, "java/lang/System", "nanoTime", "()J", false);
        ClassNode target = new ClassNode();
        target.methods.addAll(List.of(update, other));
        check(InjectionPoints.allFound(mixin(List.of("update"), "Lgame/Clock;now()J"), target), true);
        check(InjectionPoints.allFound(mixin(List.of("update(Z)V"), "now"), target), true);
        check(InjectionPoints.allFound(mixin("update", "Lgame/Runner;last:J"), target), true);
        check(InjectionPoints.allFound(mixin(List.of("update"), "Ljava/lang/System;nanoTime()J"), target), false);
        check(InjectionPoints.allFound(mixin(List.of("gone"), "Lgame/Clock;now()J"), target), false);
        check(InjectionPoints.allFound(mixin(List.of("update"), null), target), false);
        check(InjectionPoints.allFound(new ClassNode(), target), true);
        System.out.println("injection point checks OK");
    }
}
