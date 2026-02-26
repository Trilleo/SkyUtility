// java
package net.trilleo.skyutility.client.widget;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.text.MutableText;

/**
 * A simple button widget that allows players to bind a key by pressing a key on the keyboard.
 */
public class KeyBindButton extends ButtonWidget {
    private boolean isListening = false;
    private int boundKeyCode = -1;
    private KeyBindCallback callback;

    public interface KeyBindCallback {
        void onKeyBound(int keyCode);
    }

    public KeyBindButton(int x, int y, int width, int height, MutableText message, KeyBindCallback callback) {
        super(x, y, width, height, message, button -> {}, DEFAULT_NARRATION_SUPPLIER);
        this.callback = callback;
        updateDisplay();
    }

    public void onPress() {
        startListening();
    }

    @Override
    public void drawIcon(DrawContext context, int mouseX, int mouseY, float delta) {
        // No icon to draw for this button.
    }

    public void startListening() {
        isListening = true;
        this.setMessage(net.minecraft.text.Text.literal("Press any key..."));
    }

    public void stopListening() {
        isListening = false;
        updateDisplay();
    }

    public boolean isListening() {
        return isListening;
    }

    public void setBoundKey(int keyCode) {
        this.boundKeyCode = keyCode;
        stopListening();
        if (callback != null) {
            callback.onKeyBound(keyCode);
        }
    }

    public int getBoundKeyCode() {
        return boundKeyCode;
    }

    public void clearBinding() {
        this.boundKeyCode = -1;
        updateDisplay();
    }

    private void updateDisplay() {
        if (boundKeyCode == -1) {
            this.setMessage(net.minecraft.text.Text.literal("Click to bind key"));
        } else {
            String keyName = getKeyName(boundKeyCode);
            this.setMessage(net.minecraft.text.Text.literal("Bound to: " + keyName));
        }
    }

    public static String getKeyName(int keyCode) {
        // Try to get the GLFW key name
        try {
            String name = org.lwjgl.glfw.GLFW.glfwGetKeyName(keyCode, 0);
            if (name == null || name.isEmpty()) {
                return "Key " + keyCode;
            }
            return name;
        } catch (Exception e) {
            // Fallback to numeric key code
            return "Key " + keyCode;
        }
    }
}
