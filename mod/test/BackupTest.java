import java.nio.file.*;
import java.time.LocalDateTime;
import local.rimtownqol.OptionsBackup;

public class BackupTest {
    static void same(Object got, Object want) { if (!java.util.Objects.equals(got, want)) throw new AssertionError(got + " is not " + want); }
    static long files(Path dir) throws Exception { try (var all = Files.list(dir)) { return all.count(); } }
    public static void main(String[] a) throws Exception {
        Path dir = Files.createTempDirectory("rimtownqol"), options = dir.resolve("options.txt");
        LocalDateTime now = LocalDateTime.of(2026, 1, 2, 3, 4, 5);
        same(OptionsBackup.keep(options, now), null);
        Files.writeString(options, "key_mod:g");
        Path good = OptionsBackup.keep(options, now);
        same(good, dir.resolve("options.txt.rimtownqol-backup-20260102-030405"));
        // What Minecraft leaves over, and starting that fails again and again, even within the same second.
        Files.writeString(options, "key_mod:unknown");
        Path second = OptionsBackup.keep(options, now);
        same(second, dir.resolve("options.txt.rimtownqol-backup-20260102-030405-2"));
        same(OptionsBackup.keep(options, now.plusDays(1)), second);
        same(Files.readString(good), "key_mod:g");
        same(files(dir), 3L);
        try (var all = Files.list(dir)) { for (Path file : all.toList()) Files.delete(file); }
        Files.delete(dir);
        System.out.println("backup checks OK");
    }
}
