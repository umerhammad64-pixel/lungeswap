package com.example.lungeswap;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("lungeswap.properties");

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                for (String line : Files.readAllLines(FILE)) {
                    if (line.trim().startsWith("enabled=")) {
                        LungeSwapClient.enabled = Boolean.parseBoolean(line.trim().substring(8));
                    }
                }
            }
        } catch (IOException ignored) {}
    }

    public static void save() {
        try {
            Files.writeString(FILE, "enabled=" + LungeSwapClient.enabled + "\n");
        } catch (IOException ignored) {}
    }
}
