package net.iamaprogrammer.config.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import net.iamaprogrammer.WaxItemFrames;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigUtil {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ConfigUtil() {}

    public static <C extends Config> C loadOrCreate(C defaultConfig, Class<C> type) {
        Path path = path(defaultConfig);
        if (Files.notExists(path)) {
            save(defaultConfig);
            return defaultConfig;
        }

        try (Reader reader = Files.newBufferedReader(path)) {
            C config = GSON.fromJson(reader, type);
            if (config != null) {
                return config;
            }
            WaxItemFrames.LOGGER.error("Config {} is empty, using the defaults.", path);
        } catch (IOException | JsonParseException e) {
            WaxItemFrames.LOGGER.error("Could not read config {}, using the defaults.", path, e);
        }
        return defaultConfig;
    }

    public static boolean save(Config config) {
        Path path = path(config);
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(config));
            return true;
        } catch (IOException e) {
            WaxItemFrames.LOGGER.error("Could not save config {}.", path, e);
            return false;
        }
    }

    private static Path path(Config config) {
        return FabricLoader.getInstance().getConfigDir().resolve(config.fileName() + ".json");
    }
}
