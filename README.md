# Local Multiplayer

A client-side Fabric mod for Minecraft Java 26.3.

## Connection modes

- **Wi-Fi / LAN:** Open your singleplayer world, press Esc, open Local Multiplayer, then choose **Create room**. Friends on the same local network can find the world through **Find games in Wi-Fi**.
- **Direct IP:** Enter an address in `IP:port` format. This also works over a virtual LAN adapter, such as a Radmin VPN adapter, when both players are connected to the same virtual network.

The host screen lists the IPv4 addresses detected on the computer and the published port. Share the address that belongs to the network your friend is using.

Direct IP does not create a virtual network or bypass router/firewall restrictions. For players outside the same LAN or virtual network, the host must make the game server reachable from the internet.

## Build

GitHub Actions builds the mod. Download the `localmp-jar` artifact from the latest successful run in the Actions tab.
