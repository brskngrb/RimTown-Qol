import java.util.*;
import java.util.concurrent.CountDownLatch;
import local.rimtownqol.SharedTable;

public class SharedTableTest {
    static void same(Object got, Object want) { if (!got.equals(want)) throw new AssertionError(got + " is not " + want); }
    /** Whether going through the table survives an addition halfway. */
    static boolean survives(Map<String, Integer> table) {
        table.put("a", 1);
        table.put("b", 2);
        try {
            for (int ignored : table.values()) table.put("late", 3);
            return true;
        } catch (ConcurrentModificationException e) {
            return false;
        }
    }
    public static void main(String[] a) throws Exception {
        same(survives(new HashMap<>()), false);
        same(survives(new SharedTable<>()), true);
        Map<String, Integer> plain = new HashMap<>(), shared = new SharedTable<>();
        for (int i = 0; i < 500; i++) { plain.put("sound_" + i, i); shared.put("sound_" + i, i); }
        same(List.copyOf(shared.values()), List.copyOf(plain.values()));
        CountDownLatch start = new CountDownLatch(1);
        Thread adder = new Thread(() -> {
            try { start.await(); } catch (InterruptedException e) { return; }
            for (int i = 500; i < 20_000; i++) shared.put("sound_" + i, i);
        });
        adder.start();
        start.countDown();
        while (adder.isAlive()) for (int value : shared.values()) if (value < 0) throw new AssertionError();
        adder.join();
        same(shared.values().size(), 20_000);
        System.out.println("shared table checks OK");
    }
}
