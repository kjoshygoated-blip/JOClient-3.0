package com.joclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class JOConfig {
    public static final int[] PRESETS = {0x8B5CF6, 0x5B8CFF, 0x3DDC97, 0xFF5B8C, 0xFFB347, 0xFFFFFF};

    public boolean enabled = true;
    public boolean showFps = true;
    public boolean showCps = true;
    public boolean showCoords = true;
    public boolean showKeys = true;
    public boolean animated = true;
    public boolean customBars = true;
    public int bgStyle = 0;
    public int x = 6;
    public int y = 6;
    public float scale = 1.0f;
    public int accent = PRESETS[0];

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static JOConfig instance;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("joclient.json");
    }

    public static JOConfig get() {
        if (instance == null) {
            try {
                Path f = file();
                instance = Files.exists(f) ? GSON.fromJson(Files.readString(f), JOConfig.class) : new JOConfig();
            } catch (Exception e) {
                instance = new JOConfig();
            }
            if (instance == null) instance = new JOConfig();
        }
        return instance;
    }

    public void save() {
        try {
            Files.writeString(file(), GSON.toJson(this));
        } catch (Exception ignored) {
        }
    }
}
