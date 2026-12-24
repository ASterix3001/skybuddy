package dev.skybuddy;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class SkyBuddyConfig {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("skybuddy.properties");
    public static boolean enabled = true;
    public static boolean backpackShortcut = true;
    public static int buddyColor = 0xFF75D7FF;
    public static int scale = 100;
    public static int offsetX = 0;
    public static int offsetY = 0;
    public static String skin = "Cloud";

    private SkyBuddyConfig() {}

    public static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }
        Properties p = new Properties();
        try (Reader reader = Files.newBufferedReader(FILE)) {
            p.load(reader);
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            backpackShortcut = Boolean.parseBoolean(p.getProperty("backpackShortcut", "true"));
            buddyColor = (int) Long.parseLong(p.getProperty("buddyColor", "0xFF75D7FF").replace("0x", ""), 16);
            scale = clamp(Integer.parseInt(p.getProperty("scale", "100")), 60, 160);
            offsetX = clamp(Integer.parseInt(p.getProperty("offsetX", "0")), -300, 300);
            offsetY = clamp(Integer.parseInt(p.getProperty("offsetY", "0")), -200, 200);
            skin = p.getProperty("skin", "Cloud");
        } catch (Exception ignored) {
            enabled = true;
            backpackShortcut = true;
            scale = 100;
            offsetX = offsetY = 0;
            skin = "Cloud";
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("backpackShortcut", Boolean.toString(backpackShortcut));
        p.setProperty("buddyColor", String.format("0x%08X", buddyColor));
        p.setProperty("scale", Integer.toString(scale));
        p.setProperty("offsetX", Integer.toString(offsetX));
        p.setProperty("offsetY", Integer.toString(offsetY));
        p.setProperty("skin", skin);
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                p.store(writer, "SkyBuddy settings");
            }
        } catch (IOException ignored) {
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
