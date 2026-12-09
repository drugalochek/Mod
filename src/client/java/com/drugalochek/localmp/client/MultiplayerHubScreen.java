package com.drugalochek.localmp.client;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;

public final class MultiplayerHubScreen extends Screen {
    private static final int PANEL = 0xE8171C25;
    private static final int PANEL_EDGE = 0xFF303A49;
    private static final int ACCENT = 0xFF55C6A9;
    private static final int MUTED = 0xFF9AA7B7;

    private final Screen parent;
    private EditBox addressInput;
    private Button connectButton;
    private Button hostButton;
    private String status = "Выберите способ подключения.";
    private String hostedAddress = "";

    public MultiplayerHubScreen(Screen parent) {
        super(Component.literal("LOCAL MULTIPLAYER"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int panelWidth = Math.min(440, this.width - 32);
        int left = cx - panelWidth / 2;
        int top = Math.max(34, this.height / 2 - 112);

        this.addRenderableWidget(Button.builder(
            Component.literal("НАЙТИ ИГРЫ В WI-FI"),
            button -> Minecraft.getInstance().gui.setScreen(new JoinMultiplayerScreen(this))
        ).bounds(left + 18, top + 66, panelWidth - 36, 24).build());

        Minecraft minecraft = Minecraft.getInstance();
        IntegratedServer server = minecraft.getSingleplayerServer();
        this.hostButton = Button.builder(
            Component.literal(server != null && server.isPublished()
                ? "КОМНАТА УЖЕ ОТКРЫТА"
                : "СОЗДАТЬ КОМНАТУ"),
            button -> hostWorld()
        ).bounds(left + 18, top + 98, panelWidth - 36, 24).build();
        this.hostButton.active = server != null && !server.isPublished();
        this.addRenderableWidget(this.hostButton);

        this.addressInput = new EditBox(this.font, left + 18, top + 168, panelWidth - 36, 22,
            Component.literal("IP-адрес:порт"));
        this.addressInput.setMaxLength(128);
        this.addressInput.setHint(Component.literal("например, 26.x.x.x:25565"));
        this.addressInput.setValue(minecraft.options.lastMpIp);
        this.addressInput.setResponder(value -> updateConnectButton());
        this.addRenderableWidget(this.addressInput);

        this.connectButton = this.addRenderableWidget(Button.builder(
            Component.literal("ПОДКЛЮЧИТЬСЯ ПО IP"),
            button -> connectByAddress()
        ).bounds(left + 18, top + 198, panelWidth - 36, 24).build());
        updateConnectButton();

        this.addRenderableWidget(Button.builder(
            Component.literal("НАЗАД"),
            button -> minecraft.gui.setScreen(this.parent)
        ).bounds(left + 18, top + 326, panelWidth - 36, 20).build());
    }

    private void updateConnectButton() {
        if (this.connectButton != null && this.addressInput != null) {
            this.connectButton.active = ServerAddress.isValidAddress(this.addressInput.getValue().trim());
        }
    }

    private void connectByAddress() {
        String address = this.addressInput.getValue().trim();
        if (!ServerAddress.isValidAddress(address)) {
            this.status = "Проверьте адрес и порт.";
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        minecraft.options.lastMpIp = address;
        minecraft.options.save();
        ServerData data = new ServerData("Local Multiplayer", address, ServerData.Type.OTHER);
        ConnectScreenBridge.connect(this, minecraft, address, data);
    }

    private void hostWorld() {
        Minecraft minecraft = Minecraft.getInstance();
        IntegratedServer server = minecraft.getSingleplayerServer();
        if (server == null) {
            this.status = "Сначала откройте одиночный мир, затем зайдите сюда из меню паузы.";
            return;
        }

        if (server.isPublished()) {
            this.status = "Комната уже открыта.";
            if (this.hostButton != null) {
                this.hostButton.setMessage(Component.literal("КОМНАТА ОТКРЫТА"));
                this.hostButton.active = false;
            }
            return;
        }

        if (server.publishServer(MinecraftServer.MultiplayerScope.LAN, false, 0)) {
            List<String> addresses = getLocalAddresses();
            String port = Integer.toString(server.getPort());
            this.hostedAddress = addresses.isEmpty()
                ? "IP этого устройства:" + port
                : String.join("   •   ", addresses.stream().map(ip -> ip + ":" + port).toList());
            this.status = "Комната открыта. Передайте другу один из адресов ниже.";
            if (this.hostButton != null) {
                this.hostButton.setMessage(Component.literal("КОМНАТА ОТКРЫТА"));
                this.hostButton.active = false;
            }
        } else {
            this.status = "Не удалось открыть мир для подключений.";
        }
    }

    private static List<String> getLocalAddresses() {
        List<String> addresses = new ArrayList<>();
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces != null && interfaces.hasMoreElements()) {
                NetworkInterface network = interfaces.nextElement();
                if (!network.isUp() || network.isLoopback()) continue;
                Enumeration<InetAddress> inetAddresses = network.getInetAddresses();
                while (inetAddresses.hasMoreElements()) {
                    InetAddress address = inetAddresses.nextElement();
                    if (address instanceof Inet4Address && !address.isLoopbackAddress()
                        && !address.isLinkLocalAddress()) {
                        addresses.add(address.getHostAddress());
                    }
                }
            }
        } catch (Exception ignored) {
            return List.of();
        }
        addresses.sort(Comparator.comparing((String ip) -> !ip.startsWith("192.168.")
            && !ip.startsWith("10.") && !ip.startsWith("172.")));
        return addresses.stream().distinct().toList();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);

        int panelWidth = Math.min(440, this.width - 32);
        int left = this.width / 2 - panelWidth / 2;
        int top = Math.max(34, this.height / 2 - 112);
        int bottom = Math.min(this.height - 18, top + 356);

        graphics.fill(left - 1, top - 1, left + panelWidth + 1, bottom + 1, PANEL_EDGE);
        graphics.fill(left, top, left + panelWidth, bottom, PANEL);
        graphics.fill(left, top, left + panelWidth, top + 3, ACCENT);
        graphics.centeredText(this.font, Component.literal("LOCAL MULTIPLAYER"), this.width / 2, top + 18, 0xFFFFFFFF);
        graphics.centeredText(this.font, Component.literal("СОВМЕСТНАЯ ИГРА"), this.width / 2, top + 37, ACCENT);

        graphics.text(this.font, Component.literal("WI-FI / ЛОКАЛЬНАЯ СЕТЬ"), left + 18, top + 54, 0xFFFFFFFF);
        graphics.text(this.font, Component.literal("Поиск открытых миров Minecraft в вашей сети."), left + 18, top + 132, MUTED);
        graphics.text(this.font, Component.literal("RADMIN VPN / ПРЯМОЙ IP"), left + 18, top + 150, 0xFFFFFFFF);

        graphics.text(this.font, Component.literal(this.status), left + 18, top + 228, ACCENT);
        if (!this.hostedAddress.isEmpty()) {
            String[] lines = this.hostedAddress.split("   •   ");
            int y = top + 258;
            for (String line : lines) {
                graphics.text(this.font, Component.literal(line), left + 18, y, 0xFFFFFFFF);
                y += 12;
            }
        }
        graphics.text(this.font, Component.literal("Для Radmin укажите IP виртуального адаптера друга."), left + 18,
            Math.min(bottom - 12, top + 304), MUTED);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(this.parent);
    }

    private static final class ConnectScreenBridge {
        private static void connect(Screen parent, Minecraft minecraft, String address, ServerData data) {
            net.minecraft.client.gui.screens.ConnectScreen.startConnecting(
                parent, minecraft, ServerAddress.parseString(address), data, false, null
            );
        }
    }
}
