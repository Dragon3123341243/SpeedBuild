package dev.dragon.speedbuild.mixin;

import dev.dragon.speedbuild.SpeedBuildClient;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPlayNetworkHandlerMixin {
    @Inject(method = "handleBlockUpdate", at = @At("HEAD"))
    private void dragonSpeedPlacer$confirmBlockUpdate(ClientboundBlockUpdatePacket packet, CallbackInfo ci) {
        SpeedBuildClient.onServerBlockUpdate(packet.getPos());
    }
}