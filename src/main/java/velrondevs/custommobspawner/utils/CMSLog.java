package velrondevs.custommobspawner.utils;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Registro por entorno: log principal y {@code logs/CustomSpawner/<entorno>.log}. */
public final class CMSLog {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<String> STARTED = ConcurrentHashMap.newKeySet();

    private CMSLog() {
    }

    public static synchronized void info(String environment, String message) {
        LOGGER.info("[CustomSpawner/{}] {}", environment, message);
        try {
            Path directory = FMLPaths.GAMEDIR.get().resolve("logs").resolve("CustomSpawner");
            Files.createDirectories(directory);
            Path file = directory.resolve(environment + ".log");
            // Cada sesión empieza un archivo nuevo, como el original.
            StandardOpenOption mode = STARTED.add(environment) ? StandardOpenOption.TRUNCATE_EXISTING : StandardOpenOption.APPEND;
            Files.write(file, List.of("[" + LocalTime.now().withNano(0) + "] " + message), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE, mode);
        } catch (IOException e) {
            LOGGER.warn("No se pudo escribir el log del CustomSpawner", e);
        }
    }
}
