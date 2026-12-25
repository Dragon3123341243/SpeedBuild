package dev.dragon.speedbuild;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.client.MinecraftClient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class SpeedBuildConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "accurate_fastbuild.json";

    public boolean defaultEnabled = false;
    public int delayTicks = 1;
    public int targetCps = 12;
    public boolean randomizeCps = false;
    public boolean onlyBlocks = true;
    public boolean smartTargetCheck = true;
    public int responseDelayMs = 15;
    public boolean preventGhostSpam = true;
    public int confirmTimeoutMs = 100;
    public boolean showHudText = true;
    public boolean showActionBarOnToggle = true;

    public void normalize() {
        delayTicks = clamp(delayTicks, 0, 4);
        targetCps = clamp(targetCps, 1, 100);
        responseDelayMs = clamp(responseDelayMs, 0, 100);
        confirmTimeoutMs = clamp(confirmTimeoutMs, 0, 1000);
    }

    public static SpeedBuildConfig load() {
        Path path = getPath();
        try {
            if (Files.exists(path)) {
                SpeedBuildConfig loaded = GSON.fromJson(Files.readString(path, StandardCharsets.UTF_8), SpeedBuildConfig.class);
                if (loaded != null) {
                    loaded.normalize();
                    return loaded;
                }
            }
        } catch (Exception exception) {
            SpeedBuildClient.LOGGER.error("Could not read SpeedBuild config; using defaults", exception);
        }
        SpeedBuildConfig config = new SpeedBuildConfig();
        config.save();
        return config;
    }

    public void save() {
        normalize();
        Path path = getPath();
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            SpeedBuildClient.LOGGER.error("Could not save SpeedBuild config", exception);
        }
    }

    private static Path getPath() {
        return MinecraftClient.getInstance().runDirectory.toPath().resolve("config").resolve(FILE_NAME);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
