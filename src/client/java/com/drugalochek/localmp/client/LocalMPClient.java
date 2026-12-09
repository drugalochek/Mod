package com.drugalochek.localmp.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

public final class LocalMPClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen || screen instanceof PauseScreen) {
                Button localMpButton = Button.builder(
                    Component.literal("LOCAL MULTIPLAYER"),
                    button -> client.gui.setScreen(new MultiplayerHubScreen(screen))
                ).bounds(scaledWidth / 2 - 100, screen instanceof TitleScreen
                    ? scaledHeight - 78
                    : scaledHeight - 58, 200, 22).build();

                Screens.getWidgets(screen).add(localMpButton);
            }
        });
    }
}
