package local.townsfolkzhtw;

import com.eli.townsfolk.entity.TownsfolkEntity;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.PlainTextContents;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData.DataValue;
import net.minecraft.world.entity.Entity;

/** What players are told of a villager: which of the fields are words, and which of their parts. */
public final class Folk {
    private static final int[] WHOLE = {};
    private static final Map<Integer, int[]> WORDS = words();

    private static Map<Integer, int[]> words() {
        Map<Integer, int[]> all = new HashMap<>();
        Map.of("FOLK_NAME", WHOLE, "SURNAME", WHOLE, "VILLAGE_NAME", WHOLE, "ACTIVITY", WHOLE, "STATUS", WHOLE,
                "FAMILY", new int[]{0, 1}, "TRAITS", new int[]{0, 1, 2}, "RECORD", new int[]{1}).forEach((name, parts) -> {
            try {
                var field = TownsfolkEntity.class.getDeclaredField("DATA_" + name);
                field.setAccessible(true);
                all.put(((EntityDataAccessor<?>) field.get(null)).id(), parts);
            } catch (ReflectiveOperationException e) { /* another version: left in English */ }
        });
        return all;
    }

    public static List<DataValue<?>> sent(Entity entity, List<DataValue<?>> data) {
        if (!(entity instanceof TownsfolkEntity) || data == null) return data;
        return data.stream().<DataValue<?>>map(Folk::one).toList();
    }

    @SuppressWarnings("unchecked")
    private static DataValue<?> one(DataValue<?> v) {
        if (v.value() instanceof String s && WORDS.get(v.id()) instanceof int[] parts) return with((DataValue<Object>) v, parts == WHOLE ? Tr.text(s) : Tr.fields(s, "\\|", "|", parts));
        if (v.value() instanceof Optional<?> o && o.orElse(null) instanceof Component name && name.getContents() instanceof PlainTextContents text && name.getSiblings().isEmpty())
            return with((DataValue<Object>) v, Optional.of(Component.literal(Tr.text(text.text())).withStyle(name.getStyle())));
        return v;
    }

    private static DataValue<Object> with(DataValue<Object> v, Object value) { return new DataValue<>(v.id(), v.serializer(), value); }

    private Folk() {}
}
