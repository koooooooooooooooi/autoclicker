package com.example.autoclicker;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

public class Config {
    // Debug (not saved)
    public static boolean debug = false;

    // Left clicker
    public static boolean leftEnabled = false;
    public static double leftCps = 12.0;
    public static boolean leftRandomize = true;
    public static double leftRandomRange = 2.0;
    public static boolean blockDelay = true;
    public static double blockDelayMs = 50.0;
    public static boolean noHitWhileMining = true;

    // Right clicker
    public static boolean rightEnabled = false;
    public static double rightCps = 12.0;
    public static boolean rightRandomize = true;
    public static double rightRandomRange = 2.0;
    public static boolean rightNotOnSword = true;

    private static Configuration cfg;

    public static void load(File file) {
        cfg = new Configuration(file);
        cfg.load();
        leftEnabled = cfg.get("left", "enabled", false).getBoolean();
        leftCps = cfg.get("left", "cps", 12.0).getDouble();
        leftRandomize = cfg.get("left", "randomize", true).getBoolean();
        leftRandomRange = cfg.get("left", "randomRange", 2.0).getDouble();
        blockDelay = cfg.get("left", "blockDelay", true).getBoolean();
        blockDelayMs = cfg.get("left", "blockDelayMs", 50.0).getDouble();
        noHitWhileMining = cfg.get("left", "noHitWhileMining", true).getBoolean();

        rightEnabled = cfg.get("right", "enabled", false).getBoolean();
        rightCps = cfg.get("right", "cps", 12.0).getDouble();
        rightRandomize = cfg.get("right", "randomize", true).getBoolean();
        rightRandomRange = cfg.get("right", "randomRange", 2.0).getDouble();
        rightNotOnSword = cfg.get("right", "notOnSword", true).getBoolean();
    }

    public static void save() {
        if (cfg == null) return;
        cfg.get("left", "enabled", false).set(leftEnabled);
        cfg.get("left", "cps", 12.0).set(leftCps);
        cfg.get("left", "randomize", true).set(leftRandomize);
        cfg.get("left", "randomRange", 2.0).set(leftRandomRange);
        cfg.get("left", "blockDelay", true).set(blockDelay);
        cfg.get("left", "blockDelayMs", 50.0).set(blockDelayMs);
        cfg.get("left", "noHitWhileMining", true).set(noHitWhileMining);

        cfg.get("right", "enabled", false).set(rightEnabled);
        cfg.get("right", "cps", 12.0).set(rightCps);
        cfg.get("right", "randomize", true).set(rightRandomize);
        cfg.get("right", "randomRange", 2.0).set(rightRandomRange);
        cfg.get("right", "notOnSword", true).set(rightNotOnSword);
        cfg.save();
    }
}
