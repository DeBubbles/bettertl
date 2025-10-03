package me.bubbles.bettertl.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Objects;

public final class TLConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String FILE_NAME = "tlclient.json";

    private static TLConfig INSTANCE;

    /** === Instellingen === */
    public int ttlSeconds = 30; // standaard 30s
    public boolean instantping = true;

    private TLConfig() {}

    public static TLConfig get() {
        if (INSTANCE == null) load();
        return INSTANCE;
    }

    public static void load() {
        Path cfg = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);

        // maak default als niet bestaat
        if (!Files.exists(cfg)) {
            INSTANCE = new TLConfig();
            save(); // schrijft default weg
            return;
        }

        try {
            String json = Files.readString(cfg, StandardCharsets.UTF_8);
            TLConfig read = GSON.fromJson(json, TLConfig.class);
            INSTANCE = read != null ? read : new TLConfig();
            clamp();
            System.out.println("[TL] Config loaded: ttl=" + INSTANCE.ttlSeconds + "s");
            System.out.println("[TL] Config loaded: instant ping=" + INSTANCE.instantping);
        } catch (Exception e) {
            e.printStackTrace();
            // fallback
            INSTANCE = new TLConfig();
        }
    }

    public static void save() {
        try {
            Path cfg = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
            Files.createDirectories(Objects.requireNonNull(cfg.getParent()));
            String json = GSON.toJson(get());
            Files.writeString(cfg, json, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
            System.out.println("[TL] Config saved: ttl=" + get().ttlSeconds + "s");
            System.out.println("[TL] Config saved: instant ping=" + get().instantping);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** Houd TTL binnen redelijke grenzen. */
    private static void clamp() {
        if (INSTANCE.ttlSeconds < 1) INSTANCE.ttlSeconds = 1;
        if (INSTANCE.ttlSeconds > 3600) INSTANCE.ttlSeconds = 3600;
    }

    /** Direct zetten (met clamping) en opslaan. */
    public static void setTtlAndSave(int seconds) {
        get().ttlSeconds = seconds;
        clamp();
        save();
    }

    public static void setAutoPingAndSave(Boolean enabled){
        get().instantping = enabled;
        clamp();
        save();
    }
}
