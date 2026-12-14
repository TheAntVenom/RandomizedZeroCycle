package com.rzc.marker;

import com.rzc.RandomizedZeroCycle;
import com.rzc.config.Config;
import com.rzc.config.MarkerColor;
import com.rzc.dragon.FirstNode;
import io.netty.buffer.Unpooled;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

/**
 * The server half of the node marker: tells players where it is and what color it has. Each player's own game
 * draws it, which is what lets it fade for whoever is standing close. One of these belongs to each dragon.
 *
 * Packet layout: boolean visible, then (if visible) double x, double z, int rgb.
 */
public class NodeMarker {
    public static final Identifier CHANNEL = new Identifier(RandomizedZeroCycle.MOD_ID, "node_marker");

    /** Repeating the packet once a second covers players who join or enter the End mid-fight. */
    private static final int RESEND_TICKS = 20;

    private boolean visible;
    private int color;
    private int ticksUntilResend;

    /** @param node the node to mark, or null if there is nothing to mark */
    public void update(ServerWorld world, FirstNode node) {
        Config config = Config.get();

        if (node == null || !config.nodeMarker) {
            if (this.visible) {
                this.visible = false;
                PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
                buf.writeBoolean(false);
                send(world, buf);
            }
            return;
        }

        int newColor = MarkerColor.toRgb(config.nodeMarkerColor);
        if (!this.visible || newColor != this.color || --this.ticksUntilResend <= 0) {
            this.visible = true;
            this.color = newColor;
            this.ticksUntilResend = RESEND_TICKS;
            PacketByteBuf buf = new PacketByteBuf(Unpooled.buffer());
            buf.writeBoolean(true);
            buf.writeDouble(node.pos.x);
            buf.writeDouble(node.pos.z);
            buf.writeInt(newColor);
            send(world, buf);
        }
    }

    private static void send(ServerWorld world, PacketByteBuf buf) {
        CustomPayloadS2CPacket packet = new CustomPayloadS2CPacket(CHANNEL, buf);
        for (ServerPlayerEntity player : world.getPlayers()) {
            player.networkHandler.sendPacket(packet);
        }
    }
}
