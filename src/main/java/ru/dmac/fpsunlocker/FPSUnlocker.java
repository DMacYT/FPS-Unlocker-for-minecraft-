package ru.dmac.fpsunlocker;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

/**
 * Applies the user's FPS and VSync preferences to Minecraft's real video options.
 * Settings are stored in config/fpsunlocker-client.properties.
 */
@Mod(FPSUnlocker.MOD_ID)
public final class FPSUnlocker {
    public static final String MOD_ID = "fpsunlocker";

    private static final String SETTINGS_FILE = "fpsunlocker-client.properties";
    private static final String DEFAULT_FPS = "UNLIMITED";
    private static final boolean DEFAULT_VSYNC = false;

    private final Path settingsPath;
    private String selectedFps;
    private boolean vsync;
    private boolean settingsLoaded;

    public FPSUnlocker() {
        this.settingsPath = FMLPaths.CONFIGDIR.get().resolve(SETTINGS_FILE);
        loadSettings();
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
    }

    private void loadSettings() {
        Properties properties = new Properties();
        try {
            Files.createDirectories(settingsPath.getParent());
            if (Files.notExists(settingsPath)) {
                properties.setProperty("fps", DEFAULT_FPS);
                properties.setProperty("vsync", Boolean.toString(DEFAULT_VSYNC));
                saveProperties(properties);
            } else {
                try (InputStream input = Files.newInputStream(settingsPath)) {
                    properties.load(input);
                }
            }
        } catch (IOException exception) {
            System.err.println("[FPS Unlocker] Could not read settings: " + exception.getMessage());
        }

        selectedFps = normalizeFps(properties.getProperty("fps", DEFAULT_FPS));
        vsync = Boolean.parseBoolean(properties.getProperty("vsync", Boolean.toString(DEFAULT_VSYNC)));
        settingsLoaded = true;
    }

    private String normalizeFps(String value) {
        return switch (value.trim().toUpperCase()) {
            case "60", "120", "144", "165", "240", "360", "UNLIMITED" -> value.trim().toUpperCase();
            default -> DEFAULT_FPS;
        };
    }

    private int getFpsLimit() {
        if ("UNLIMITED".equals(selectedFps)) {
            return Options.UNLIMITED_FRAMERATE_CUTOFF;
        }
        return Integer.parseInt(selectedFps);
    }

    private void onClientTick(ClientTickEvent.Post event) {
        if (!settingsLoaded) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.options == null) {
            return;
        }

        Options options = minecraft.options;
        boolean changed = false;

        int targetFps = getFpsLimit();
        if (options.framerateLimit().get() != targetFps) {
            options.framerateLimit().set(targetFps);
            changed = true;
        }

        if (options.enableVsync().get() != vsync) {
            options.enableVsync().set(vsync);
            changed = true;
        }

        if (changed) {
            options.save();
        }
    }

    private void saveProperties(Properties properties) throws IOException {
        try (OutputStream output = Files.newOutputStream(settingsPath)) {
            properties.store(output, "FPS Unlocker settings. fps: 60, 120, 144, 165, 240, 360, UNLIMITED; vsync: true/false");
        }
    }
}
