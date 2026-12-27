package local.townsfolkzhtw.mixin;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Sends the text of Townsfolk through Tr where it leaves for a player. What the mod decides by or saves stays English. */
public final class Rewire implements IMixinConfigPlugin {
    private static final String TR = "local/townsfolkzhtw/Tr", CLIENT = "local/townsfolkzhtw/OnClient", MOD = "com/eli/townsfolk/";
    private static final String STRING = "Ljava/lang/String;", TEXT = "(" + STRING + ")" + STRING;
    /** Methods whose first text is translated on the way in, or whose answer is on the way out. */
    private static final Map<String, String> IN = Map.of("network/TalkReplyPayload.send", "lines",
            "client/screen/LedgerScreen.trim", "text", "client/screen/MayorScreen.trim", "text", "client/screen/MissionBoardScreen.trim", "text");
    private static final Map<String, String> OUT = Map.of("village/LedgerReport.build", "ledger", "block/MissionBoardBlock.pack", "notice");

    @Override public void postApply(String name, ClassNode c, String mixin, IMixinInfo info) {
        String here = c.name.substring(MOD.length()) + ".";
        for (MethodNode m : c.methods) {
            // The name tag is saved with the villager.
            boolean names = here.equals("entity/TownsfolkEntity.") && calls(m, "setCustomName");
            for (AbstractInsnNode step : m.instructions) if (step instanceof MethodInsnNode call) redirect(call, names);
            if (sends(m)) for (AbstractInsnNode step : m.instructions.toArray()) if (step instanceof FieldInsnNode f && f.getOpcode() == Opcodes.GETFIELD && f.owner.equals(MOD + "village/Village") && f.name.equals("name"))
                m.instructions.insert(f, new MethodInsnNode(Opcodes.INVOKESTATIC, TR, "text", TEXT, false));
            if (IN.containsKey(here + m.name)) enter(m, IN.get(here + m.name));
            // Two builds: the shorter only passes on what the longer made.
            if (OUT.containsKey(here + m.name) && m.desc.endsWith(")" + STRING) && !calls(m, m.name)) leave(m, OUT.get(here + m.name));
        }
    }

    /** Makes the packet of a screen that has the village's name for a title. */
    private static boolean sends(MethodNode m) {
        for (AbstractInsnNode step : m.instructions) if (step instanceof MethodInsnNode call && call.name.equals("<init>") && (call.owner.equals(MOD + "network/MayorDataPayload") || call.owner.equals(MOD + "network/MissionDataPayload"))) return true;
        return false;
    }

    private static boolean calls(MethodNode m, String name) {
        for (AbstractInsnNode step : m.instructions) if (step instanceof MethodInsnNode call && call.name.equals(name)) return true;
        return false;
    }

    private static void redirect(MethodInsnNode call, boolean names) {
        if (call.owner.equals("net/minecraft/network/chat/Component") && call.getOpcode() == Opcodes.INVOKESTATIC && (call.name.equals("literal") && !names || call.name.equals("translatable"))) {
            call.owner = TR;
            call.itf = false;
        } else if (call.getOpcode() == Opcodes.INVOKEVIRTUAL && (call.owner.equals("net/minecraft/client/gui/GuiGraphics") && call.name.startsWith("draw") && call.desc.startsWith("(Lnet/minecraft/client/gui/Font;" + STRING)
                || call.owner.equals("net/minecraft/client/gui/Font") && call.name.equals("width") && call.desc.equals("(" + STRING + ")I"))) {
            call.setOpcode(Opcodes.INVOKESTATIC);
            call.desc = "(L" + call.owner + ";" + call.desc.substring(1);
            call.owner = CLIENT;
        }
    }

    private static void enter(MethodNode m, String how) {
        int at = (m.access & Opcodes.ACC_STATIC) != 0 ? 0 : 1;
        for (Type t : Type.getArgumentTypes(m.desc)) {
            if (!t.getDescriptor().equals(STRING)) { at += t.getSize(); continue; }
            InsnList first = new InsnList();
            first.add(new VarInsnNode(Opcodes.ALOAD, at));
            first.add(new MethodInsnNode(Opcodes.INVOKESTATIC, TR, how, TEXT, false));
            first.add(new VarInsnNode(Opcodes.ASTORE, at));
            m.instructions.insert(first);
            return;
        }
    }

    private static void leave(MethodNode m, String how) {
        for (AbstractInsnNode step : m.instructions.toArray()) if (step.getOpcode() == Opcodes.ARETURN) m.instructions.insertBefore(step, new MethodInsnNode(Opcodes.INVOKESTATIC, TR, how, TEXT, false));
    }

    @Override public void onLoad(String pkg) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public boolean shouldApplyMixin(String target, String mixin) { return true; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String t, ClassNode c, String m, IMixinInfo i) {}
}
