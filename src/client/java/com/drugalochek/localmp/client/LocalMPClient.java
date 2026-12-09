package com.drugalochek.localmp.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

public final class LocalMPClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen) {
                Button localMpButton = Button.builder(
                    Component.literal("Local Multiplayer"),
                    button -> client.gui.setScreen(new MultiplayerHubScreen(screen))
                ).bounds(scaledWidth / 2 - 100, scaledHeight - 52, 200, 20).build();

                Screens.getWidgets(screen).add(localMpButton);
            }
        });
    }
}
