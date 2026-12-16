package ru.dmac.fpsunlocker.client;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;
import static ru.dmac.fpsunlocker.FPSUnlocker.MOD_ID;
@EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ClientEvents {
    private static final KeyMapping OPEN_SETTINGS = new KeyMapping(
            "key.fpsunlocker.open_settings", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O,
            "key.categories.fpsunlocker");
    private ClientEvents() {}
    @SubscribeEvent public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(OPEN_SETTINGS);
    }
    @EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT)
    public static final class GameEvents {
        private GameEvents() {}
        @SubscribeEvent public static void onKeyInput(InputEvent.Key event) {
            while (OPEN_SETTINGS.consumeClick()) Minecraft.getInstance().setScreen(new FpsSettingsScreen());
        }
    }
}
