package com.rzc.mixin.client;

import com.rzc.marker.NodeMarker;
import com.rzc.marker.NodeMarkerClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {

    @Shadow private MinecraftClient client;

    @Inject(method = "onCustomPayload", at = @At("HEAD"), cancellable = true)
    private void rzc$receiveNodeMarker(CustomPayloadS2CPacket packet, CallbackInfo ci) {
        if (NodeMarker.CHANNEL.equals(packet.getChannel())) {
            NodeMarkerClient.handlePacket(this.client, packet.getData());
            ci.cancel();
        }
    }
}
