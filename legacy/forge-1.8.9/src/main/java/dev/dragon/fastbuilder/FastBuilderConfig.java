package dev.dragon.fastbuilder;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

public final class FastBuilderConfig {
    private static Configuration config;

    public static boolean enabled = false;
    public static int delayTicks = 0;
    public static int targetCps = 12;
    public static int responseDelayMs = 0;
    public static int antiGhostTimeoutMs = 150;
    public static boolean smartCheck = true;
    public static boolean randomCps = false;

    private FastBuilderConfig() {}

    public static void load() {
        File file = new File("config/FastBuilder-1.8.9.cfg");
        config = new Configuration(file);
        sync();
    }

    public static void sync() {
        enabled = config.getBoolean("enabled", "general", false, "Fast Builder starts disabled.");
        delayTicks = config.getInt("delayTicks", "timing", 0, 0, 4, "Additional delay in game ticks.");
        targetCps = config.getInt("targetCps", "timing", 12, 1, 100, "Target placement attempts per second.");
        responseDelayMs = config.getInt("responseDelayMs", "timing", 0, 0, 100, "Minimum interval in milliseconds.");
        antiGhostTimeoutMs = config.getInt("antiGhostTimeoutMs", "smart", 150, 0, 1000, "Pending placement timeout.");
        smartCheck = config.getBoolean("smartCheck", "smart", true, "Avoid repeating an unconfirmed placement at the same target.");
        randomCps = config.getBoolean("randomCps", "timing", false, "Randomize the CPS target by up to two.");
        if (config.hasChanged()) config.save();
    }

    public static void save() {
        if (config == null) return;
        config.get("general", "enabled", false).set(enabled);
        config.get("timing", "delayTicks", 0).set(delayTicks);
        config.get("timing", "targetCps", 12).set(targetCps);
        config.get("timing", "responseDelayMs", 0).set(responseDelayMs);
        config.get("smart", "antiGhostTimeoutMs", 150).set(antiGhostTimeoutMs);
        config.get("smart", "smartCheck", true).set(smartCheck);
        config.get("timing", "randomCps", false).set(randomCps);
        config.save();
    }
}
