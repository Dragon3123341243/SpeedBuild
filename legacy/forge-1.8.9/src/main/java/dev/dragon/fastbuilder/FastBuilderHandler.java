package dev.dragon.fastbuilder;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class FastBuilderHandler {
    private final Minecraft mc = Minecraft.getMinecraft();
    private long nextAttemptAt;
    private long pendingUntil;
    private BlockPos pendingTarget;
    private int renderTicks;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (FastBuilderMod.toggleKey != null && FastBuilderMod.toggleKey.isPressed()) {
            FastBuilderMod.toggle();
        }
        if (FastBuilderMod.settingsKey != null && FastBuilderMod.settingsKey.isPressed()) {
            mc.displayGuiScreen(new FastBuilderScreen());
        }
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (mc.theWorld == null || mc.thePlayer == null || mc.playerController == null) return;
        if (mc.currentScreen != null || !FastBuilderConfig.enabled) return;
        if (!mc.gameSettings.keyBindUseItem.isKeyDown()) return;
        if (mc.thePlayer.isUsingItem()) return;

        ItemStack held = mc.thePlayer.getHeldItem();
        if (held == null || !(held.getItem() instanceof ItemBlock)) return;

        MovingObjectPosition hit = mc.objectMouseOver;
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;

        long now = System.currentTimeMillis();
        if (FastBuilderConfig.smartCheck && pendingTarget != null) {
            if (mc.theWorld.getBlockState(pendingTarget).getBlock() != Blocks.air) {
                pendingTarget = null;
                pendingUntil = 0L;
            } else if (now < pendingUntil) {
                return;
            } else {
                pendingTarget = null;
            }
        }

        int cps = FastBuilderConfig.targetCps;
        if (FastBuilderConfig.randomCps) {
            cps = Math.max(1, Math.min(100, cps + (int)(Math.random() * 5) - 2));
        }
        long cpsInterval = (long)Math.ceil(1000.0D / cps);
        long tickInterval = FastBuilderConfig.delayTicks * 50L;
        long interval = Math.max(cpsInterval, Math.max(tickInterval, FastBuilderConfig.responseDelayMs));
        if (now < nextAttemptAt) return;

        boolean placed = mc.playerController.onPlayerRightClick(
            mc.thePlayer,
            mc.theWorld,
            held,
            hit.getBlockPos(),
            hit.sideHit,
            hit.hitVec
        );
        nextAttemptAt = now + interval;

        if (placed && FastBuilderConfig.smartCheck && FastBuilderConfig.antiGhostTimeoutMs > 0) {
            pendingTarget = hit.getBlockPos().offset(hit.sideHit);
            pendingUntil = now + FastBuilderConfig.antiGhostTimeoutMs;
        }
    }
}
