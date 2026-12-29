package local.rimtownqol;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;

/** A table that one mod may go through while another still adds to it. Keeps the order of a HashMap, which decides the order of registration. */
public final class SharedTable<K, V> extends HashMap<K, V> {
    @Override public synchronized V put(K key, V value) { return super.put(key, value); }

    /** What is there now: later additions are not in it. */
    @Override public synchronized Collection<V> values() { return Collections.unmodifiableList(new ArrayList<>(super.values())); }
}
