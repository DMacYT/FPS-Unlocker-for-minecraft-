package ru.dmac.fpsunlocker;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Settings screen for FPS presets and VSync.
 */
public final class FpsSettingsScreen extends Screen {
    private final Screen parent;

    public FpsSettingsScreen(Screen parent) {
        super(Component.translatable("screen.fpsunlocker.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int buttonWidth = 220;
        int x = (width - buttonWidth) / 2;
        int y = height / 2 - 42;

        addRenderableWidget(Button.builder(fpsLabel(), button -> {
            FPSUnlocker.cycleFpsPreset();
            rebuildWidgets();
        }).bounds(x, y, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(vsyncLabel(), button -> {
            FPSUnlocker.toggleVsync();
            rebuildWidgets();
        }).bounds(x, y + 28, buttonWidth, 20).build());

        addRenderableWidget(Button.builder(Component.translatable("screen.fpsunlocker.done"), button ->
            minecraft.gui.setScreen(parent)
        ).bounds(x, y + 68, buttonWidth, 20).build());
    }

    private static Component fpsLabel() {
        String preset = FPSUnlocker.getSelectedFps();
        String value = "UNLIMITED".equals(preset) ? "Unlimited" : preset;
        return Component.translatable("screen.fpsunlocker.fps_limit", value);
    }

    private static Component vsyncLabel() {
        return Component.translatable(
            "screen.fpsunlocker.vsync",
            Component.translatable(FPSUnlocker.isVsyncEnabled()
                ? "options.on"
                : "options.off")
        );
    }
}
