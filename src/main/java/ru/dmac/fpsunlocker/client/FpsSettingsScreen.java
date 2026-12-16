package ru.dmac.fpsunlocker.client;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
public final class FpsSettingsScreen extends Screen {
    private static final int[] LIMITS = {60, 120, 144, 165, 240, 360, 260};
    private int selectedLimit;
    public FpsSettingsScreen() { super(Component.literal("FPS Unlocker")); }
    @Override protected void init() {
        int center = this.width / 2;
        int top = this.height / 2 - 42;
        this.selectedLimit = findSelectedLimit();
        this.addRenderableWidget(Button.builder(limitLabel(), button -> {
            this.selectedLimit = (this.selectedLimit + 1) % LIMITS.length;
            Minecraft.getInstance().options.framerateLimit().set(LIMITS[this.selectedLimit]);
            button.setMessage(limitLabel());
        }).bounds(center - 100, top, 200, 20).build());
        this.addRenderableWidget(Button.builder(vsyncLabel(), button -> {
            var option = Minecraft.getInstance().options.enableVsync();
            option.set(!option.get());
            button.setMessage(vsyncLabel());
        }).bounds(center - 100, top + 28, 200, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("Готово"), button -> this.onClose())
                .bounds(center - 100, top + 62, 200, 20).build());
    }
    private int findSelectedLimit() {
        int current = Minecraft.getInstance().options.framerateLimit().get();
        for (int i = 0; i < LIMITS.length; i++) if (LIMITS[i] == current) return i;
        return LIMITS.length - 1;
    }
    private Component limitLabel() {
        int value = LIMITS[this.selectedLimit];
        return Component.literal("Лимит FPS: " + (value == 260 ? "Без ограничений" : value));
    }
    private Component vsyncLabel() {
        boolean enabled = Minecraft.getInstance().options.enableVsync().get();
        return Component.literal("Вертикальная синхронизация: " + (enabled ? "ВКЛ" : "ВЫКЛ"));
    }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 76, 0xFFFFFF);
        graphics.drawCenteredString(this.font, "Настройки применяются сразу и сохраняются игрой.",
                this.width / 2, this.height / 2 + 68, 0xA0A0A0);
    }
    @Override public boolean isPauseScreen() { return false; }
}
