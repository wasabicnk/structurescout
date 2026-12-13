package com.structurescout.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class ScoutConfig {
    public boolean enabled = true;
    public int x = 6;               // lề so với cạnh màn hình
    public int y = 6;
    public boolean alignRight = false;
    public int scanRadiusChunks = 8; // bán kính quét block entity quanh người chơi
    public int linkDistance = 40;    // khoảng cách gom spawner/vault thành 1 chamber (chế độ ước tính)

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static ScoutConfig inst = new ScoutConfig();
    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("structurescout.json"); }

    public static ScoutConfig get() { return inst; }

    public static void load() {
        try {
            if (Files.exists(file())) try (Reader r = Files.newBufferedReader(file())) {
                ScoutConfig c = GSON.fromJson(r, ScoutConfig.class);
                if (c != null) inst = c;
            }
        } catch (Exception e) { inst = new ScoutConfig(); }
        inst.scanRadiusChunks = Math.max(2, Math.min(16, inst.scanRadiusChunks));
        inst.linkDistance = Math.max(16, Math.min(96, inst.linkDistance));
        save();
    }

    public static void save() {
        try (Writer w = Files.newBufferedWriter(file())) { GSON.toJson(inst, w); } catch (Exception ignored) {}
    }
}
