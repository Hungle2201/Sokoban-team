import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class LevelLector implements AutoCloseable {
    private final Scanner scanner;

    public LevelLector(InputStream input) {
        scanner = new Scanner(input, StandardCharsets.UTF_8);
    }

    public Level readNextLevel() {
        Level level = new Level();
        int row = 0;
        int players = 0;
        int boxes = 0;
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.isBlank()) {
                if (row > 0) {
                    break;
                }
                continue;
            }
            if (line.startsWith(";")) {
                level.fixName(line.substring(1).strip());
                continue;
            }
            for (int column = 0; column < line.length(); column++) {
                switch (line.charAt(column)) {
                    case '#': level.addWall(row, column); break;
                    case '+': level.addTarget(row, column);
                    case '@': level.addPlayer(row, column); players++; break;
                    case '*': level.addTarget(row, column);
                    case '$': level.addBox(row, column); boxes++; break;
                    case '.': level.addTarget(row, column); break;
                    case ' ': break;
                    default: throw new IllegalArgumentException("Invalid map symbol: " + line.charAt(column));
                }
            }
            row++;
        }
        if (scanner.ioException() != null) {
            throw new java.io.UncheckedIOException(scanner.ioException());
        }
        if (row == 0) {
            return null;
        }
        if (players != 1 || boxes == 0 || boxes != level.nbTarget || level.isFinished()) {
            throw new IllegalArgumentException("Invalid starting position in level " + level.name());
        }
        return level;
    }

    @Override
    public void close() {
        scanner.close();
    }
}
