package sdams.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public final class FileUtil {
    private static final Map<String, String> FILES = Map.of(
            "users", "users.txt", "classes", "classes.txt", "bookings", "bookings.txt",
            "payments", "payments.txt", "ratings", "ratings.txt", "equipment", "equipment.txt",
            "issues", "facility_issues.txt", "attendance", "attendance.txt");

    private FileUtil() { }

    public static Path path(String key) {
        String file = FILES.get(key);
        if (file == null) throw new IllegalArgumentException("Unknown data file");
        return Path.of("data", file);
    }

    public static List<String> readLines(String key) throws IOException {
        Path path = path(key);
        Files.createDirectories(path.getParent());
        if (Files.notExists(path)) Files.createFile(path);
        return Files.readAllLines(path, StandardCharsets.UTF_8);
    }

    public static void replaceLines(String key, List<String> lines) throws IOException {
        Path path = path(key);
        Files.createDirectories(path.getParent());
        Path temporary = Files.createTempFile(path.getParent(), path.getFileName().toString(), ".tmp");
        try {
            Files.write(temporary, lines, StandardCharsets.UTF_8);
            try {
                Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
