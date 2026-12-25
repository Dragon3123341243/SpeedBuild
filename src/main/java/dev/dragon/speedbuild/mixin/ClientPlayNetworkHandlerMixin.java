package dev.dragon.speedbuild.mixin;

import dev.dragon.speedbuild.SpeedBuildClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {
    @Inject(method = "onBlockUpdate", at = @At("HEAD"))
    private void speedbuild$confirmBlockUpdate(BlockUpdateS2CPacket packet, CallbackInfo ci) {
        SpeedBuildClient.onServerBlockUpdate(packet.getPos());
    }
}
