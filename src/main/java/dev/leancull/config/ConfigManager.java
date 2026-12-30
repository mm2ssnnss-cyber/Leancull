package dev.leancull.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class ConfigManager {
    private static final Logger LOG = LoggerFactory.getLogger("leancull");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("leancull.json");
    private static ModConfig config = new ModConfig();

    public static ModConfig get() {
        return config;
    }

    public static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }
        try {
            ModConfig read = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), ModConfig.class);
            if (read != null) {
                read.sanitize();
                config = read;
            }
        } catch (IOException | RuntimeException e) {
            LOG.error("Could not read {}, using defaults", FILE, e);
            try {
                Files.copy(FILE, FILE.resolveSibling("leancull.json.bak"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException backupError) {
                LOG.error("Could not back up the broken config", backupError);
            }
        }
    }

    public static void save() {
        config.sanitize();
        try {
            Path tmp = FILE.resolveSibling("leancull.json.tmp");
            Files.writeString(tmp, GSON.toJson(config), StandardCharsets.UTF_8);
            Files.move(tmp, FILE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LOG.error("Could not save {}", FILE, e);
        }
    }
}
