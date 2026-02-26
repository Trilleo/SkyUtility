package net.trilleo.skyutility.client.data;

import com.google.gson.JsonObject;

/**
 * Represents a single command keybind entry.
 * Contains a command string and the bound key code.
 */
public class CommandKeybind {
    private String command;
    private int keyCode;

    public CommandKeybind(String command, int keyCode) {
        this.command = command;
        this.keyCode = keyCode;
    }

    public String getCommand() {
        return command;
    }

    public void setCommand(String command) {
        this.command = command;
    }

    public int getKeyCode() {
        return keyCode;
    }

    public void setKeyCode(int keyCode) {
        this.keyCode = keyCode;
    }

    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("command", command);
        json.addProperty("keyCode", keyCode);
        return json;
    }

    public static CommandKeybind fromJson(JsonObject json) {
        String command = json.get("command").getAsString();
        int keyCode = json.get("keyCode").getAsInt();
        return new CommandKeybind(command, keyCode);
    }

    @Override
    public String toString() {
        return "CommandKeybind{" +
                "command='" + command + '\'' +
                ", keyCode=" + keyCode +
                '}';
    }
}

