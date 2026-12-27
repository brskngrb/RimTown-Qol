package local.rimtownqol;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Stream;

/** Copies of options.txt beside it, each under its own time: when starting fails twice, the second one has only what the first left over. */
public final class OptionsBackup {
    private static final String MARK = ".rimtownqol-backup-";
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    /** The copy of the file as it is now, an earlier one if that is the same, or null if there is no file. */
    public static Path keep(Path options, LocalDateTime now) throws IOException {
        if (!Files.exists(options)) return null;
        for (Path old : existing(options)) if (Files.mismatch(old, options) < 0) return old;
        Path copy = options.resolveSibling(options.getFileName() + MARK + TIME.format(now));
        for (int n = 2; Files.exists(copy); n++) copy = options.resolveSibling(options.getFileName() + MARK + TIME.format(now) + "-" + n);
        return Files.copy(options, copy);
    }

    private static List<Path> existing(Path options) throws IOException {
        try (Stream<Path> files = Files.list(options.toAbsolutePath().getParent())) {
            return files.filter(f -> f.getFileName().toString().startsWith(options.getFileName() + MARK)).toList();
        }
    }

    private OptionsBackup() {}
}
