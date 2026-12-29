package dev.dragon.speedbuild.mixin;

import dev.dragon.speedbuild.SpeedBuildClient;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.BlockItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftClientMixin {
    @Shadow private int rightClickDelay;

    @Inject(method = "tick", at = @At("HEAD"))
    private void dragonSpeedPlacer$resetBlockCooldown(CallbackInfo ci) {
        Minecraft client = (Minecraft) (Object) this;
        if (SpeedBuildClient.shouldHandle(client)
                && client.player.getMainHandItem().getItem() instanceof BlockItem) {
            this.rightClickDelay = 0;
        }
    }

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void dragonSpeedPlacer$gateBlockUse(CallbackInfo ci) {
        Minecraft client = (Minecraft) (Object) this;
        if (SpeedBuildClient.isEnabled()
                && client.player != null
                && client.player.getMainHandItem().getItem() instanceof BlockItem
                && !SpeedBuildClient.allowVanillaPlacement(client)) {
            ci.cancel();
        }
    }
}