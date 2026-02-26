// java
        package net.trilleo.skyutility.client.screen;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.trilleo.skyutility.client.widget.KeyBindButton;
import net.trilleo.skyutility.client.data.CommandKeybind;
import net.trilleo.skyutility.client.data.KeybindManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Screen for managing command keybinds.
 * Allows players to add, remove, and modify keybinds.
 */
public class KeybindMenuScreen extends Screen {
    private static final int ENTRY_HEIGHT = 40;
    private static final int PADDING = 10;
    private static final int LIST_START_Y = 80;

    private final Screen parent;
    private final KeybindManager manager;
    private final List<KeybindEntry> entries = new ArrayList<>();

    private TextFieldWidget commandInput;
    private KeyBindButton keyBindButton;
    private int listScrollY = 0;
    private KeybindEntry activeEntry = null;
    private int editingIndex = -1;

    // Guard to ensure background blur is applied only once per frame
    private boolean backgroundRenderedThisFrame = false;

    public KeybindMenuScreen(Screen parent) {
        super(Text.literal("Command Keybinds"));
        this.parent = parent;
        this.manager = KeybindManager.getInstance();
    }

    @Override
    protected void init() {
        super.init();
        this.entries.clear();

        // Load existing keybinds into entries
        for (int i = 0; i < manager.getKeybindCount(); i++) {
            CommandKeybind kb = manager.getKeybind(i);
            entries.add(new KeybindEntry(i, kb.getCommand(), kb.getKeyCode()));
        }

        // Create command input field
        commandInput = new TextFieldWidget(this.textRenderer, this.width / 2 - 100, 30, 200, 20, Text.literal("Command"));
        commandInput.setMaxLength(256);
        this.addDrawableChild(commandInput);

        // Create key bind button
        keyBindButton = new KeyBindButton(this.width / 2 + 110, 30, 80, 20,
                Text.literal("Bind Key"), keyCode -> {
            if (activeEntry != null) {
                activeEntry.keyCode = keyCode;
            }
        });
        this.addDrawableChild(keyBindButton);

        // Create add button
        ButtonWidget addButton = ButtonWidget.builder(Text.literal("Add"), button -> addNewKeybind())
                .dimensions(this.width / 2 - 100, 55, 80, 20)
                .build();
        this.addDrawableChild(addButton);

        // Create done button
        ButtonWidget doneButton = ButtonWidget.builder(Text.literal("Done"), button -> onClose())
                .dimensions(this.width / 2 + 20, 55, 80, 20)
                .build();
        this.addDrawableChild(doneButton);

        updateDisplay();
    }

    // Override renderBackground to ensure blur/background is only applied once per frame.
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float tickDelta) {
        if (backgroundRenderedThisFrame) return;
        backgroundRenderedThisFrame = true;
        super.renderBackground(context, mouseX, mouseY, tickDelta);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float tickDelta) {
        // reset per-frame guard, then call background once via our override
        backgroundRenderedThisFrame = false;
        this.renderBackground(context, mouseX, mouseY, tickDelta);

        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 10, 0xFFFFFF);

        // Draw keybinds list
        int listHeight = this.height - LIST_START_Y - 50;
        context.enableScissor(0, LIST_START_Y, this.width, LIST_START_Y + listHeight);

        int yOffset = LIST_START_Y - listScrollY;
        for (KeybindEntry entry : entries) {
            if (yOffset >= LIST_START_Y && yOffset < LIST_START_Y + listHeight) {
                drawKeybindEntry(context, entry, yOffset, mouseX, mouseY);
            }
            yOffset += ENTRY_HEIGHT + PADDING;
        }

        context.disableScissor();

        // Draw duplicate warnings
        drawDuplicateWarnings(context);

        super.render(context, mouseX, mouseY, tickDelta);
    }

    private void drawKeybindEntry(DrawContext context, KeybindEntry entry, int y, int mouseX, int mouseY) {
        // Background
        context.fill(PADDING, y, this.width - PADDING, y + ENTRY_HEIGHT, 0xFF8B8B8B);
        if (activeEntry == entry) {
            context.fill(PADDING, y, this.width - PADDING, y + ENTRY_HEIGHT, 0xFFAA7700);
        }

        // Command display
        String displayCommand = entry.command.length() > 30 ? entry.command.substring(0, 30) + "..." : entry.command;
        context.drawText(this.textRenderer, "Command: " + displayCommand, PADDING + 5, y + 5, 0xFFFFFF, false);

        // Key display
        String keyName = entry.keyCode == -1 ? "Not set" : KeyBindButton.getKeyName(entry.keyCode);
        context.drawText(this.textRenderer, "Key: " + keyName, PADDING + 5, y + 18, 0xFFFFFF, false);

        // Remove button
        int removeX = this.width - PADDING - 70;
        boolean removeHovered = mouseX >= removeX && mouseX < removeX + 60 && mouseY >= y && mouseY < y + ENTRY_HEIGHT;
        context.fill(removeX, y + 8, removeX + 60, y + 32, removeHovered ? 0xFFCC0000 : 0xFF990000);
        context.drawCenteredTextWithShadow(this.textRenderer, "Remove", removeX + 30, y + 15, 0xFFFFFF);
    }

    private void drawDuplicateWarnings(DrawContext context) {
        Map<Integer, List<String>> duplicates = manager.findDuplicateBindings();
        if (!duplicates.isEmpty()) {
            int warningY = this.height - 80;
            context.fill(PADDING, warningY, this.width - PADDING, this.height - 10, 0xFF330000);
            context.drawCenteredTextWithShadow(this.textRenderer, "⚠ Duplicate Key Bindings Detected!", this.width / 2, warningY + 5, 0xFFFF0000);

            int lineY = warningY + 20;
            for (Map.Entry<Integer, List<String>> entry : duplicates.entrySet()) {
                String keyName = KeyBindButton.getKeyName(entry.getKey());
                String commands = String.join(", ", entry.getValue());
                String text = keyName + " -> " + commands;
                if (text.length() > 80) {
                    text = text.substring(0, 77) + "...";
                }
                context.drawText(this.textRenderer, text, PADDING + 10, lineY, 0xFFFF6666, false);
                lineY += 12;
            }
        }
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        listScrollY = (int) Math.max(0, listScrollY - verticalAmount * 10);
        int maxScroll = Math.max(0, entries.size() * (ENTRY_HEIGHT + PADDING) - (this.height - LIST_START_Y - 60));
        listScrollY = (int) Math.min(listScrollY, maxScroll);
        return true;
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int listHeight = this.height - LIST_START_Y - 50;
        int yOffset = LIST_START_Y - listScrollY;

        for (KeybindEntry entry : entries) {
            if (mouseY >= yOffset && mouseY < yOffset + ENTRY_HEIGHT && mouseX >= PADDING && mouseX < this.width - PADDING) {
                // Check if remove button was clicked
                int removeX = this.width - PADDING - 70;
                if (mouseX >= removeX && mouseX < removeX + 60) {
                    removeKeybind(entry.index);
                    return true;
                }

                // Entry was clicked
                activeEntry = entry;
                editingIndex = entry.index;
                commandInput.setText(entry.command);
                keyBindButton.clearBinding();
                if (entry.keyCode != -1) {
                    keyBindButton.setBoundKey(entry.keyCode);
                }
                return true;
            }
            yOffset += ENTRY_HEIGHT + PADDING;
        }

        // Handle key press for key binding
        if (keyBindButton.isListening()) {
            keyBindButton.setBoundKey((int) mouseX); // Placeholder - actual key binding happens on keyPressed
            return true;
        }

        // Let children handle clicks - just let default rendering handle it
        return false;
    }

    // Note: keyPressed is not overridden as it's called by handleInput in newer versions

    private void addNewKeybind() {
        String command = commandInput.getText().trim();
        if (command.isEmpty()) {
            return;
        }

        int keyCode = keyBindButton.getBoundKeyCode();
        if (keyCode == -1) {
            return;
        }

        // If we're editing an existing entry
        if (activeEntry != null && editingIndex >= 0 && editingIndex < manager.getKeybindCount()) {
            manager.updateKeybind(editingIndex, new CommandKeybind(command, keyCode));
            activeEntry = null;
            editingIndex = -1;
        } else {
            // Adding new entry
            manager.addKeybind(new CommandKeybind(command, keyCode));
        }

        commandInput.setText("");
        keyBindButton.clearBinding();
        updateDisplay();
    }

    private void removeKeybind(int index) {
        manager.removeKeybind(index);
        if (activeEntry != null && activeEntry.index == index) {
            activeEntry = null;
            editingIndex = -1;
            commandInput.setText("");
            keyBindButton.clearBinding();
        }
        updateDisplay();
    }

    private void updateDisplay() {
        entries.clear();
        for (int i = 0; i < manager.getKeybindCount(); i++) {
            CommandKeybind kb = manager.getKeybind(i);
            entries.add(new KeybindEntry(i, kb.getCommand(), kb.getKeyCode()));
        }
    }

    public void onClose() {
        manager.saveKeybinds();
        this.client.setScreen(parent);
    }

    public boolean shouldCloseOnEsc() {
        return true;
    }

    /**
     * Represents a single keybind entry in the UI.
     */
    private static class KeybindEntry {
        int index;
        String command;
        int keyCode;

        KeybindEntry(int index, String command, int keyCode) {
            this.index = index;
            this.command = command;
            this.keyCode = keyCode;
        }
    }
}
