package net.trilleo.skyutility.client;

import net.fabricmc.api.ClientModInitializer;
import net.trilleo.skyutility.client.event.KeybindEventHandler;
import net.trilleo.skyutility.client.data.KeybindManager;

public class SkyutilityClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        // Initialize keybind manager and load keybinds
        KeybindManager.getInstance().loadKeybinds();

        // Register keybind event handler
        KeybindEventHandler.register();
    }
}
