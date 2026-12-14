package com.rzc.marker;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.PacketByteBuf;

/** The client half of the node marker: keeps the one marker in the world in line with what the server says. */
@Environment(EnvType.CLIENT)
public final class NodeMarkerClient {
    private static NodeMarkerParticle marker;

    private NodeMarkerClient() {
    }

    public static void handlePacket(MinecraftClient client, PacketByteBuf buf) {
        if (!buf.readBoolean()) {
            client.execute(NodeMarkerClient::hide);
            return;
        }
        double x = buf.readDouble();
        double z = buf.readDouble();
        int rgb = buf.readInt();
        client.execute(() -> show(client, x, z, rgb));
    }

    private static void show(MinecraftClient client, double x, double z, int rgb) {
        if (client.world == null) {
            return;
        }
        if (marker == null || !marker.isAt(client.world, x, z)) {
            hide();
            marker = new NodeMarkerParticle(client.world, x, z);
            client.particleManager.addParticle(marker);
        }
        marker.setColor(rgb);
    }

    private static void hide() {
        if (marker != null) {
            marker.markDead();
            marker = null;
        }
    }
}
