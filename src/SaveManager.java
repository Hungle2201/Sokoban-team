import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

final class SaveManager {
    record Progress(int level, String moves, long seconds) {}

    private final Path path;

    SaveManager(Path path) {
        this.path = path.toAbsolutePath();
    }

    boolean exists() {
        return Files.isRegularFile(path);
    }

    void save(Progress progress) throws IOException {
        Properties data = new Properties();
        data.setProperty("version", "1");
        data.setProperty("level", Integer.toString(progress.level()));
        data.setProperty("moves", progress.moves());
        data.setProperty("seconds", Long.toString(progress.seconds()));
        Files.createDirectories(path.getParent());
        Path temporary = Files.createTempFile(path.getParent(), "progress-", ".tmp");
        try {
            try (OutputStream output = Files.newOutputStream(temporary)) {
                data.store(output, "Sokoban Java");
            }
            try {
                Files.move(temporary, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }

    Progress load() throws IOException {
        Properties data = new Properties();
        try (InputStream input = Files.newInputStream(path)) {
            data.load(input);
            String moves = data.getProperty("moves");
            long seconds = Long.parseLong(data.getProperty("seconds"));
            int level = Integer.parseInt(data.getProperty("level"));
            if (!"1".equals(data.getProperty("version")) || moves == null || seconds < 0
                    || seconds > Long.MAX_VALUE / 1_000_000_000L || level < 0) {
                throw new IOException("Dữ liệu lưu không hợp lệ");
            }
            return new Progress(level, moves, seconds);
        } catch (IllegalArgumentException e) {
            throw new IOException("Dữ liệu lưu không hợp lệ", e);
        }
    }
}
