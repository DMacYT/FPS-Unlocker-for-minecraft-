package ru.dmac.fpsunlocker;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

/**
 * Applies FPS and VSync preferences to Minecraft's real video options.
 * Settings are stored in config/fpsunlocker-client.properties.
 */
@Mod(FPSUnlocker.MOD_ID)
public final class FPSUnlocker {
    public static final String MOD_ID = "fpsunlocker";

    private static final String SETTINGS_FILE = "fpsunlocker-client.properties";
    private static final String DEFAULT_FPS = "UNLIMITED";
    private static final boolean DEFAULT_VSYNC = false;
    private static final String[] FPS_PRESETS = {"60", "120", "144", "165", "240", "360", "UNLIMITED"};

    private static Path settingsPath;
    private static String selectedFps = DEFAULT_FPS;
    private static boolean vsync = DEFAULT_VSYNC;
    private static boolean settingsLoaded;

    public FPSUnlocker() {
        settingsPath = FMLPaths.CONFIGDIR.get().resolve(SETTINGS_FILE);
        loadSettings();
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
        NeoForge.EVENT_BUS.addListener(this::onScreenInit);
    }

    private static void loadSettings() {
        Properties properties = new Properties();
        try {
            Files.createDirectories(settingsPath.getParent());
            if (Files.notExists(settingsPath)) {
                properties.setProperty("fps", DEFAULT_FPS);
                properties.setProperty("vsync", Boolean.toString(DEFAULT_VSYNC));
                writeProperties(properties);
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

    private static String normalizeFps(String value) {
        String normalized = value.trim().toUpperCase();
        for (String preset : FPS_PRESETS) {
            if (preset.equals(normalized)) {
                return preset;
            }
        }
        return DEFAULT_FPS;
    }

    public static String getSelectedFps() {
        return selectedFps;
    }

    public static boolean isVsyncEnabled() {
        return vsync;
    }

    public static void cycleFpsPreset() {
        int current = 0;
        for (int i = 0; i < FPS_PRESETS.length; i++) {
            if (FPS_PRESETS[i].equals(selectedFps)) {
                current = i;
                break;
            }
        }
        selectedFps = FPS_PRESETS[(current + 1) % FPS_PRESETS.length];
        saveSettings();
    }

    public static void toggleVsync() {
        vsync = !vsync;
        saveSettings();
    }

    private static int getFpsLimit() {
        if ("UNLIMITED".equals(selectedFps)) {
            return Options.UNLIMITED_FRAMERATE_CUTOFF;
        }
        return Integer.parseInt(selectedFps);
    }

    private static void saveSettings() {
        if (!settingsLoaded) {
            return;
        }
        Properties properties = new Properties();
        properties.setProperty("fps", selectedFps);
        properties.setProperty("vsync", Boolean.toString(vsync));
        try {
            writeProperties(properties);
        } catch (IOException exception) {
            System.err.println("[FPS Unlocker] Could not save settings: " + exception.getMessage());
        }
    }

    private static void writeProperties(Properties properties) throws IOException {
        Files.createDirectories(settingsPath.getParent());
        try (OutputStream output = Files.newOutputStream(settingsPath)) {
            properties.store(output, "FPS Unlocker settings");
        }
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

    private void onScreenInit(ScreenEvent.Init.Post event) {
        Screen screen = event.getScreen();
        if (screen instanceof OptionsScreen) {
            int buttonWidth = 200;
            int x = (screen.width - buttonWidth) / 2;
            int y = screen.height - 52;
            event.addListener(Button.builder(Component.translatable("screen.fpsunlocker.open"), button ->
                    Minecraft.getInstance().gui.setScreen(new FpsSettingsScreen(screen)))
                .bounds(x, y, buttonWidth, 20)
                .build());
        }
    }
}
