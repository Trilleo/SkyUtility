package net.trilleo.skyutility.client.event;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.trilleo.skyutility.client.data.CommandKeybind;
import net.trilleo.skyutility.client.data.KeybindManager;
import net.trilleo.skyutility.client.screen.KeybindMenuScreen;

import java.util.List;

/**
 * Handles key press events and executes bound commands.
 */
public class KeybindEventHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger("SkyUtility");
    private static KeyBinding openMenuKeyBinding;
    private static boolean[] keyStates = new boolean[GLFW.GLFW_KEY_LAST + 1];

    /**
     * Registers the keybind event handler.
     */
    public static void register() {
        // Register the /keybind command key binding (K key)
        openMenuKeyBinding = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.skyutility.open_keybind_menu",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_K,
            KeyBinding.Category.MISC
        ));

        // Register the client tick event to check for key presses
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            handleKeyPresses(client);
            handleOpenMenuKey(client);
        });

        LOGGER.info("Keybind event handler registered");
    }

    /**
     * Handles key presses for command keybinds.
     */
    private static void handleKeyPresses(MinecraftClient client) {
        if (client.player == null || (client.isInSingleplayer() && client.isPaused())) {
            return;
        }

        // Check if the client is in chat or other input screen
        if (client.currentScreen != null) {
            return;
        }

        KeybindManager manager = KeybindManager.getInstance();
        List<CommandKeybind> keybinds = manager.getKeybinds();

        // Check each keybind
        for (CommandKeybind keybind : keybinds) {
            int keyCode = keybind.getKeyCode();
            boolean isPressed = GLFW.glfwGetKey(client.getWindow().getHandle(), keyCode) == GLFW.GLFW_PRESS;

            // Check if key transitioned from not pressed to pressed
            if (isPressed && !keyStates[keyCode]) {
                executeCommand(client, keybind.getCommand());
            }

            keyStates[keyCode] = isPressed;
        }
    }

    /**
     * Handles opening the keybind menu.
     */
    private static void handleOpenMenuKey(MinecraftClient client) {
        while (openMenuKeyBinding.wasPressed()) {
            if (client.player != null) {
                client.setScreen(new KeybindMenuScreen(client.currentScreen));
            }
        }
    }

    /**
     * Executes a command on behalf of the player.
     */
    private static void executeCommand(MinecraftClient client, String command) {
        if (client.player == null || client.getNetworkHandler() == null) {
            return;
        }

        try {
            // Ensure the command starts with /
            String commandToExecute = command;
            if (!commandToExecute.startsWith("/")) {
                commandToExecute = "/" + commandToExecute;
            }

            // Send the command to the server
            ClientPlayNetworkHandler handler = client.getNetworkHandler();
            // For Minecraft 1.21.11, use the correct constructor with just the message
            handler.sendChatMessage(commandToExecute);

            LOGGER.debug("Executed keybind command: {}", command);
        } catch (Exception e) {
            LOGGER.error("Failed to execute keybind command: {}", command, e);
        }
    }
}











