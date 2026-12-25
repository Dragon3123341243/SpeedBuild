package dev.dragon.speedbuild.mixin;

import dev.dragon.speedbuild.SpeedBuildClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Shadow private int itemUseCooldown;

    @Inject(method = "tick", at = @At("HEAD"))
    private void speedbuild$resetBlockCooldown(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        if (SpeedBuildClient.shouldHandle(client)
                && client.player.getMainHandStack().getItem() instanceof BlockItem) {
            this.itemUseCooldown = 0;
        }
    }

    @Inject(method = "doItemUse", at = @At("HEAD"), cancellable = true)
    private void speedbuild$gateBlockUse(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        if (SpeedBuildClient.isEnabled()
                && client.player != null
                && client.player.getMainHandStack().getItem() instanceof BlockItem
                && !SpeedBuildClient.allowVanillaPlacement(client)) {
            ci.cancel();
        }
    }
}
