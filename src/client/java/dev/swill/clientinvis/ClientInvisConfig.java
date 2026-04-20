package dev.swill.clientinvis;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ClientInvisConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("clientinvis.json");

    public int teleportKey = org.lwjgl.glfw.GLFW.GLFW_KEY_V;
    public double teleportDistance = 8.0;
    public int packetSteps = 8;

    public double targetX = 0.0;
    public double targetY = 64.0;
    public double targetZ = 0.0;

    public static ClientInvisConfig load() {
        if (!Files.exists(FILE)) {
            ClientInvisConfig defaults = new ClientInvisConfig();
            defaults.save();
            return defaults;
        }

        try {
            String json = Files.readString(FILE);
            ClientInvisConfig cfg = GSON.fromJson(json, ClientInvisConfig.class);
            if (cfg == null) {
                cfg = new ClientInvisConfig();
            }
            cfg.validate();
            return cfg;
        } catch (Exception e) {
            ClientInvisConfig fallback = new ClientInvisConfig();
            fallback.save();
            return fallback;
        }
    }

    public void save() {
        validate();
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException ignored) {
        }
    }

    public void validate() {
        if (teleportDistance < 1.0) teleportDistance = 1.0;
        if (teleportDistance > 128.0) teleportDistance = 128.0;
        if (packetSteps < 1) packetSteps = 1;
        if (packetSteps > 64) packetSteps = 64;
        if (targetY < -64) targetY = -64;
        if (targetY > 320) targetY = 320;
    }
}
