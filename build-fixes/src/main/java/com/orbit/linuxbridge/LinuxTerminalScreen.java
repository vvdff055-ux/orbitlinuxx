package com.orbit.linuxbridge;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import java.io.IOException;
import java.util.List;

final class LinuxTerminalScreen extends Screen {
    private final Screen parent;
    private LinuxProcess shell;
    private TextFieldWidget command;
    private String status = "Starting WSL...";
    private int scroll;

    LinuxTerminalScreen(Screen parent) { super(Text.literal("ORBIT Linux Terminal")); this.parent = parent; }

    @Override protected void init() {
        try { shell = LinuxProcess.get(); status = shell.isAlive() ? "Connected to local WSL" : "WSL stopped"; }
        catch (IOException e) { status = "Cannot start WSL: " + e.getMessage(); }
        command = new TextFieldWidget(textRenderer, 12, height - 48, width - 110, 20, Text.literal("Linux command"));
        command.setMaxLength(2048);
        command.setPlaceholder(Text.literal("Enter Linux command…"));
        addDrawableChild(command);
        addDrawableChild(ButtonWidget.builder(Text.literal("Run"), b -> runCommand()).dimensions(width - 90, height - 48, 78, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> client.setScreen(parent)).dimensions(width - 90, 8, 78, 20).build());
        setInitialFocus(command);
    }

    private void runCommand() {
        if (shell == null) { status = "WSL is not available. Install WSL + Ubuntu first."; return; }
        String value = command.getText().trim();
        if (value.isEmpty()) return;
        if (value.equalsIgnoreCase("clear")) { shell.lines().clear(); command.setText(""); return; }
        if (value.equalsIgnoreCase("help")) {
            shell.lines().add("Commands: help, clear, pwd, ls, uname -a, whoami, date, and normal Linux commands.");
            shell.lines().add("This is a local shell. It does not send commands to the Minecraft server.");
            command.setText(""); return;
        }
        try { shell.lines().add("$ " + value); shell.send(value); status = "Command sent"; }
        catch (IOException e) { status = "Command failed: " + e.getMessage(); }
        command.setText("");
    }

    @Override public boolean keyPressed(KeyInput input) {
        int keyCode = input.key();
        if (command != null && command.isFocused() && keyCode == 257) { runCommand(); return true; }
        if (keyCode == 265) { scroll = Math.min(scroll + 3, 300); return true; }
        if (keyCode == 264) { scroll = Math.max(0, scroll - 3); return true; }
        return super.keyPressed(input);
    }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.fill(8, 8, width - 8, height - 58, 0xE8101724);
        ctx.drawText(textRenderer, "ORBIT / LINUX TERMINAL", 16, 14, 0xFF8BD5FF, false);
        ctx.drawText(textRenderer, status, 16, 28, 0xFFB6C8D9, false);
        if (shell != null) {
            List<String> lines = shell.lines();
            int visible = Math.max(1, (height - 100) / 11);
            int end = Math.max(0, lines.size() - scroll);
            int start = Math.max(0, end - visible);
            int y = 46;
            for (int i = start; i < end; i++) {
                String line = lines.get(i);
                if (line.length() > 150) line = line.substring(0, 147) + "...";
                ctx.drawText(textRenderer, line, 16, y, 0xFFE2EAF2, false);
                y += 11;
            }
        }
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override public void close() { if (client != null) client.setScreen(parent); }
}
