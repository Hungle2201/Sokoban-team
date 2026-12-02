package Global;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Configuration {
    private static final Configuration INSTANCE = new Configuration();
    private final Properties properties = new Properties();
    private final Logger logger = Logger.getLogger("Sokoban.Logger");

    public static InputStream charge(String name) {
        InputStream resource = Configuration.class.getClassLoader().getResourceAsStream(name);
        if (resource != null) {
            return resource;
        }
        try {
            return Files.newInputStream(Path.of("rsc", name));
        } catch (IOException e) {
            throw new UncheckedIOException("Khong tim thay tai nguyen: " + name, e);
        }
    }

    private Configuration() {
        try (InputStream defaults = charge("default.cfg")) {
            properties.load(defaults);
            Path override = Path.of(System.getProperty("user.home"), ".sokoban");
            if (Files.isRegularFile(override)) {
                try (InputStream input = Files.newInputStream(override)) {
                    properties.load(input);
                }
            }
            logger.setLevel(Level.parse(properties.getProperty("LogLevel", "WARNING")));
        } catch (RuntimeException | IOException e) {
            logger.warning("Cannot load settings: " + e.getMessage());
        }
    }

    public static Configuration instance() {
        return INSTANCE;
    }

    public Logger logger() {
        return logger;
    }
}
