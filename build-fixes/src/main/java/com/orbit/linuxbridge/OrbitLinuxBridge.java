package com.orbit.linuxbridge;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class OrbitLinuxBridge implements ClientModInitializer {
    @Override public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!(screen instanceof GameMenuScreen)) return;
            ButtonWidget button = ButtonWidget.builder(Text.literal("Linux System"), b ->
                    client.setScreen(new LinuxHomeScreen(screen)))
                    .dimensions(screen.width / 2 - 100, screen.height - 54, 200, 20).build();
            ((ScreenAccessor) screen).orbitLinuxBridge$addDrawableChild(button);
        });
    }
}
