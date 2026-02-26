package net.trilleo.skyutility.client.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/**
 * Manages command keybinds with persistence and validation.
 * Handles loading/saving from JSON file and detecting duplicate key bindings.
 */
public class KeybindManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("SkyUtility");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final String CONFIG_DIR = "config/skyutility";
    private static final String KEYBINDS_FILE = "keybinds.json";

    private final List<CommandKeybind> keybinds = new ArrayList<>();
    private static KeybindManager instance;

    private KeybindManager() {
        loadKeybinds();
    }

    /**
     * Gets the singleton instance of KeybindManager.
     */
    public static KeybindManager getInstance() {
        if (instance == null) {
            instance = new KeybindManager();
        }
        return instance;
    }

    /**
     * Loads keybinds from the JSON file.
     */
    public void loadKeybinds() {
        try {
            File configDir = getConfigDirectory();
            File keybindsFile = new File(configDir, KEYBINDS_FILE);

            if (keybindsFile.exists()) {
                try (FileReader reader = new FileReader(keybindsFile)) {
                    JsonObject json = GSON.fromJson(reader, JsonObject.class);
                    if (json != null && json.has("keybinds")) {
                        keybinds.clear();
                        try {
                            JsonArray array = json.getAsJsonArray("keybinds");
                            array.forEach(element -> {
                                try {
                                    keybinds.add(CommandKeybind.fromJson(element.getAsJsonObject()));
                                } catch (Exception e) {
                                    LOGGER.warn("Failed to load keybind: {}", e.getMessage());
                                }
                            });
                            LOGGER.info("Loaded {} keybinds", keybinds.size());
                        } catch (ClassCastException e) {
                            LOGGER.warn("Keybinds format is invalid, resetting: {}", e.getMessage());
                            keybinds.clear();
                            saveKeybinds();
                        }
                    }
                }
            } else {
                LOGGER.info("Keybinds file not found, creating new file");
                saveKeybinds();
            }
        } catch (Exception e) {
            LOGGER.error("Failed to load keybinds", e);
        }
    }

    /**
     * Saves keybinds to the JSON file.
     */
    public void saveKeybinds() {
        try {
            File configDir = getConfigDirectory();
            if (!configDir.exists() && !configDir.mkdirs()) {
                LOGGER.error("Failed to create config directory");
                return;
            }

            File keybindsFile = new File(configDir, KEYBINDS_FILE);

            JsonObject json = new JsonObject();
            JsonArray array = new JsonArray();
            keybinds.forEach(kb -> array.add(kb.toJson()));
            json.add("keybinds", array);

            try (FileWriter writer = new FileWriter(keybindsFile)) {
                GSON.toJson(json, writer);
                LOGGER.info("Saved {} keybinds", keybinds.size());
            }
        } catch (IOException e) {
            LOGGER.error("Failed to save keybinds", e);
        }
    }

    /**
     * Gets the config directory for the mod.
     */
    private File getConfigDirectory() {
        Path configPath = MinecraftClient.getInstance().runDirectory.toPath().resolve(CONFIG_DIR);
        return configPath.toFile();
    }

    /**
     * Adds a new keybind.
     */
    public void addKeybind(CommandKeybind keybind) {
        keybinds.add(keybind);
        saveKeybinds();
    }

    /**
     * Removes a keybind by index.
     */
    public void removeKeybind(int index) {
        if (index >= 0 && index < keybinds.size()) {
            keybinds.remove(index);
            saveKeybinds();
        }
    }

    /**
     * Updates a keybind at the given index.
     */
    public void updateKeybind(int index, CommandKeybind keybind) {
        if (index >= 0 && index < keybinds.size()) {
            keybinds.set(index, keybind);
            saveKeybinds();
        }
    }

    /**
     * Gets all keybinds.
     */
    public List<CommandKeybind> getKeybinds() {
        return new ArrayList<>(keybinds);
    }

    /**
     * Gets a keybind by index.
     */
    public CommandKeybind getKeybind(int index) {
        if (index >= 0 && index < keybinds.size()) {
            return keybinds.get(index);
        }
        return null;
    }

    /**
     * Finds all duplicate key bindings.
     * Returns a map of key codes to the list of commands bound to that key.
     */
    public Map<Integer, List<String>> findDuplicateBindings() {
        Map<Integer, List<String>> keyToCommands = new HashMap<>();

        for (CommandKeybind kb : keybinds) {
            keyToCommands.computeIfAbsent(kb.getKeyCode(), k -> new ArrayList<>())
                    .add(kb.getCommand());
        }

        // Filter to only keep keys with multiple bindings
        Map<Integer, List<String>> duplicates = new HashMap<>();
        keyToCommands.forEach((key, commands) -> {
            if (commands.size() > 1) {
                duplicates.put(key, commands);
            }
        });

        return duplicates;
    }

    /**
     * Checks if there are any duplicate key bindings.
     */
    public boolean hasDuplicateBindings() {
        return !findDuplicateBindings().isEmpty();
    }

    /**
     * Clears all keybinds.
     */
    public void clearKeybinds() {
        keybinds.clear();
        saveKeybinds();
    }

    /**
     * Gets the number of keybinds.
     */
    public int getKeybindCount() {
        return keybinds.size();
    }
}

