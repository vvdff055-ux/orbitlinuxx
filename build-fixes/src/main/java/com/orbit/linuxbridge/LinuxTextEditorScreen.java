package com.orbit.linuxbridge;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Lightweight in-game multiline text editor for small Linux text/config files. */
final class LinuxTextEditorScreen extends Screen {
    private final Screen parent;
    private final String path;
    private final StringBuilder content;
    private String status = "Type to edit • Enter = new line • Backspace = delete";
    private int cursor;
    private int firstVisibleLine;

    LinuxTextEditorScreen(Screen parent, String path, String contents) {
        super(Text.literal("ORBIT Text Editor"));
        this.parent = parent;
        this.path = path;
        this.content = new StringBuilder(contents == null ? "" : contents);
        this.cursor = this.content.length();
    }

    @Override protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> save())
                .dimensions(width - 154, 8, 68, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> client.setScreen(parent))
                .dimensions(width - 80, 8, 68, 20).build());
    }

    private void save() {
        try { LinuxCommands.writeFile(path, content.toString()); status = "Saved successfully"; }
        catch (IOException e) { status = "Save failed: " + e.getMessage(); }
    }

    @Override public boolean charTyped(CharInput input) {
        int codepoint = input.codepoint();
        int charCount = Character.charCount(codepoint);
        if (Character.isValidCodePoint(codepoint) && !Character.isISOControl(codepoint)
                && content.length() + charCount <= 16000) {
            String inserted = new String(Character.toChars(codepoint));
            content.insert(cursor, inserted);
            cursor += inserted.length();
            return true;
        }
        return super.charTyped(input);
    }

    @Override public boolean keyPressed(KeyInput input) {
        int keyCode = input.key();
        if (keyCode == 256) { client.setScreen(parent); return true; }
        if (keyCode == 257 || keyCode == 335) {
            if (content.length() < 16000) content.insert(cursor++, '\n');
            return true;
        }
        if (keyCode == 259 && cursor > 0) { content.deleteCharAt(--cursor); return true; }
        if (keyCode == 261 && cursor < content.length()) { content.deleteCharAt(cursor); return true; }
        if (keyCode == 263 && cursor > 0) { cursor--; return true; }
        if (keyCode == 262 && cursor < content.length()) { cursor++; return true; }
        if (keyCode == 265) { firstVisibleLine = Math.max(0, firstVisibleLine - 3); return true; }
        if (keyCode == 264) { firstVisibleLine += 3; return true; }
        if ((input.modifiers() & 2) != 0 && keyCode == 83) { save(); return true; }
        return super.keyPressed(input);
    }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        ctx.fill(6, 5, width - 6, height - 5, 0xE8101724);
        ctx.drawText(textRenderer, "ORBIT TEXT EDITOR", 12, 12, 0xFF8BD5FF, false);
        ctx.drawText(textRenderer, path, 12, 25, 0xFFE2EAF2, false);
        List<String> lines = new ArrayList<>(List.of(content.toString().split("\\n", -1)));
        int maxLines = Math.max(1, (height - 72) / 12);
        int maxStart = Math.max(0, lines.size() - maxLines);
        firstVisibleLine = Math.min(firstVisibleLine, maxStart);
        int y = 48;
        for (int i = firstVisibleLine; i < lines.size() && i < firstVisibleLine + maxLines; i++) {
            String line = lines.get(i);
            if (line.length() > 180) line = line.substring(0, 177) + "...";
            ctx.drawText(textRenderer, String.format("%3d  %s", i + 1, line), 12, y, 0xFFE2EAF2, false);
            y += 12;
        }
        ctx.drawText(textRenderer, status, 12, height - 18, 0xFFB6C8D9, false);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override public void close() { if (client != null) client.setScreen(parent); }
}
