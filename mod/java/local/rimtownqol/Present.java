package local.rimtownqol;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;

/** Whether the player's world holds any entity of some kinds at all, looked up once per tick. Render thread only. */
public final class Present {
    private final Class<?>[] kinds;
    private ClientLevel level;
    private long tick;
    private boolean any;

    /** Kinds are class names, as the mods they are from may be missing. */
    public Present(String... names) {
        kinds = new Class<?>[names.length];
        for (int i = 0; i < names.length; i++) kinds[i] = find(names[i]);
    }

    /** True also when it cannot be known. */
    public boolean any() {
        ClientLevel now = Minecraft.getInstance().level;
        if (now == null) return true;
        for (Class<?> kind : kinds) if (kind == null) return true;
        if (now != level || now.getGameTime() != tick) {
            level = now;
            tick = now.getGameTime();
            any = search(now);
        }
        return any;
    }

    private boolean search(ClientLevel in) {
        for (Entity e : in.entitiesForRendering()) for (Class<?> kind : kinds) if (kind.isInstance(e)) return true;
        return false;
    }

    private static Class<?> find(String name) {
        try { return Class.forName(name, false, Present.class.getClassLoader()); } catch (Throwable t) { return null; }
    }
}
