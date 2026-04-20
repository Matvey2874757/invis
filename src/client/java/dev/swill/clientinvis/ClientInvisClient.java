package dev.swill.clientinvis;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public final class ClientInvisClient implements ClientModInitializer {
    private static boolean invisEnabled = false;

    private static KeyBinding invisToggleKey;
    private static KeyBinding menuKey;
    private static KeyBinding teleportKey;

    private static ClientInvisConfig config;

    @Override
    public void onInitializeClient() {
        config = ClientInvisConfig.load();

        invisToggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.clientinvis.toggle_invis",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                "category.clientinvis"
        ));

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.clientinvis.open_menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.clientinvis"
        ));

        teleportKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.clientinvis.teleport",
                InputUtil.Type.KEYSYM,
                config.teleportKey,
                "category.clientinvis"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(this::onClientTick);
    }

    private void onClientTick(MinecraftClient client) {
        while (invisToggleKey.wasPressed()) {
            invisEnabled = !invisEnabled;
            if (client.player != null) {
                client.player.sendMessage(Text.literal("Client invisibility: " + (invisEnabled ? "ON" : "OFF")), true);
            }
        }

        while (menuKey.wasPressed()) {
            client.setScreen(new TpConfigScreen(client.currentScreen));
        }

        while (teleportKey.wasPressed()) {
            boolean ok = PacketTeleportController.teleportForwardWithPackets(client, config.teleportDistance, config.packetSteps);
            if (client.player != null) {
                client.player.sendMessage(Text.literal(ok ? "Packet TP executed" : "Packet TP failed"), true);
            }
        }
    }

    public static boolean isInvisEnabled() {
        return invisEnabled;
    }

    public static ClientInvisConfig getConfig() {
        return config;
    }

    public static void saveConfig() {
        config.save();
    }

    public static void updateTeleportKey(int glfwKeyCode) {
        config.teleportKey = glfwKeyCode;
        teleportKey.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(glfwKeyCode));
        KeyBinding.updateKeysByCode();
        saveConfig();
    }
}
