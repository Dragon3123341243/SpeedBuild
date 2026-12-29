package dev.dragon.speedbuild;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.BlockPos;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class SpeedBuildClient implements ClientModInitializer {
    public static final String MOD_ID = "speedbuild";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static SpeedBuildConfig CONFIG;
    public static final PlacementTracker TRACKER = new PlacementTracker();

    private static KeyMapping toggleKey;
    private static KeyMapping menuKey;
    private static boolean enabled;
    private static long clientTick;
    private static long lastPlaceTick = Long.MIN_VALUE / 2;
    private static long nextAllowedPlaceMs;

    @Override
    public void onInitializeClient() {
        CONFIG = SpeedBuildConfig.load();
        enabled = CONFIG.defaultEnabled;
        KeyMapping.Category category = KeyMapping.Category.register(
                ResourceLocation.fromNamespaceAndPath(MOD_ID, "main"));
        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.speedbuild.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, category));
        menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.speedbuild.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        ClientTickEvents.END_CLIENT_TICK.register(SpeedBuildClient::onClientTick);
        HudElementRegistry.addLast(ResourceLocation.fromNamespaceAndPath(MOD_ID, "status"),
                SpeedBuildClient::renderHud);
        LOGGER.info("Dragon Speed Placer initialized (default state: {})", enabled ? "ON" : "OFF");
    }

    private static void onClientTick(Minecraft client) {
        clientTick++;
        while (toggleKey.consumeClick()) setEnabledFromMenu(!enabled);
        while (menuKey.consumeClick()) {
            if (client.screen == null) client.setScreen(new SpeedBuildScreen());
        }
    }

    public static boolean isEnabled() { return enabled; }

    public static boolean shouldHandle(Minecraft client) {
        if (!enabled || client.player == null || client.level == null || client.gameMode == null) return false;
        if (client.screen != null || !client.options.keyUse.isDown()) return false;
        if (client.player.isUsingItem()) return false;
        return client.player.getMainHandItem().getItem() instanceof BlockItem;
    }

    /** Vanilla performs placement and sends its normal interaction packet; this mod only rate-limits the input. */
    public static boolean allowVanillaPlacement(Minecraft client) {
        if (!shouldHandle(client)) return true;
        if (!(client.hitResult instanceof BlockHitResult hit)) return false;

        long now = System.currentTimeMillis();
        BlockPos placementPos = hit.getBlockPos().relative(hit.getDirection());

        if (CONFIG.delayTicks > 0 && clientTick - lastPlaceTick < CONFIG.delayTicks) return false;

        int cps = Math.max(1, Math.min(30, CONFIG.targetCps));
        long cpsIntervalMs = (1000L + cps - 1L) / cps;
        long minimumIntervalMs = Math.max(cpsIntervalMs, CONFIG.responseDelayMs);
        if (now < nextAllowedPlaceMs) return false;

        if (CONFIG.preventGhostSpam && CONFIG.smartTargetCheck
                && TRACKER.isPending(placementPos, hit.getDirection(), now, CONFIG.confirmTimeoutMs)) return false;

        lastPlaceTick = clientTick;
        if (CONFIG.preventGhostSpam && CONFIG.smartTargetCheck && CONFIG.confirmTimeoutMs > 0)
            TRACKER.mark(placementPos, hit.getDirection(), now);
        nextAllowedPlaceMs = now + minimumIntervalMs;
        return true;
    }

    public static void onServerBlockUpdate(BlockPos pos) { TRACKER.confirm(pos); }

    private static void renderHud(GuiGraphicsExtractor graphics) {
        Minecraft client = Minecraft.getInstance();
        if (!CONFIG.showHudText || client.player == null || client.options.hideGui) return;
        String label = "Dragon Speed Placer " + (enabled ? "ON" : "OFF");
        int color = enabled ? 0xFF55E6A5 : 0xFF9AA0AA;
        int x = 8, y = 8;
        graphics.fill(x - 4, y - 3, x + client.font.width(label) + 7, y + 13, 0xB812141A);
        graphics.fill(x - 4, y - 3, x - 2, y + 13, enabled ? 0xFF55E6A5 : 0xFF656B78);
        graphics.text(client.font, label, x, y, color, true);
    }

    static void setEnabledFromMenu(boolean value) {
        enabled = value;
        TRACKER.clear();
        Minecraft client = Minecraft.getInstance();
        if (CONFIG.showActionBarOnToggle && client.player != null) {
            client.player.displayClientMessage(Component.literal(
                    "Dragon Speed Placer: " + (enabled ? "§aON" : "§cOFF")), true);
        }
    }

    static void saveConfig() { CONFIG.save(); }
}