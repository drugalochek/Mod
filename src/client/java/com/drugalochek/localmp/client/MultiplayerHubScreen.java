package com.drugalochek.localmp.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.network.chat.Component;

public final class MultiplayerHubScreen extends Screen {
    private final Screen parent;

    public MultiplayerHubScreen(Screen parent) {
        super(Component.literal("LOCAL MULTIPLAYER"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        this.addRenderableWidget(Button.builder(
            Component.literal("LAN / Direct Connect / Servers"),
            button -> Minecraft.getInstance().gui.setScreen(new JoinMultiplayerScreen(this))
        ).bounds(centerX - 115, centerY - 12, 230, 24).build());

        this.addRenderableWidget(Button.builder(
            Component.literal("Back"),
            button -> Minecraft.getInstance().gui.setScreen(this.parent)
        ).bounds(centerX - 115, centerY + 22, 230, 20).build());
    }
}
