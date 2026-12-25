package dev.dragon.speedbuild;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.BlockItem;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.ThreadLocalRandom;

public final class SpeedBuildClient implements ClientModInitializer {
    public static final String MOD_ID = "speedbuild";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static SpeedBuildConfig CONFIG;
    public static final PlacementTracker TRACKER = new PlacementTracker();

    private static KeyBinding toggleKey;
    private static KeyBinding menuKey;
    private static boolean enabled;
    private static long clientTick;
    private static long lastPlaceTick = Long.MIN_VALUE / 2;
    private static long targetChangedAt;
    private static String currentTarget = "";
    private static long nextAllowedPlaceMs;

    @Override
    public void onInitializeClient() {
        CONFIG = SpeedBuildConfig.load();
        enabled = CONFIG.defaultEnabled;
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.speedbuild.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, category));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.speedbuild.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        ClientTickEvents.END_CLIENT_TICK.register(SpeedBuildClient::onClientTick);
        HudElementRegistry.addLast(Identifier.of(MOD_ID, "status"), (context, tickCounter) -> renderHud(context));
        LOGGER.info("SpeedBuild initialized (default state: {})", enabled ? "ON" : "OFF");
    }

    private static void onClientTick(MinecraftClient client) {
        clientTick++;
        while (toggleKey.wasPressed()) {
            setEnabledFromMenu(!enabled);
        }
        while (menuKey.wasPressed()) {
            if (client.currentScreen == null) client.setScreen(new SpeedBuildScreen());
        }
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static boolean shouldHandle(MinecraftClient client) {
        if (!enabled || client.player == null || client.world == null || client.interactionManager == null) return false;
        if (client.currentScreen != null || !client.options.useKey.isPressed()) return false;
        if (client.player.isUsingItem()) return false;
        return !CONFIG.onlyBlocks || client.player.getMainHandStack().getItem() instanceof BlockItem;
    }

    /** Gate the vanilla placement call; vanilla still performs the real interaction and packet. */
    public static boolean allowVanillaPlacement(MinecraftClient client) {
        if (!shouldHandle(client)) return true;
        if (!(client.crosshairTarget instanceof BlockHitResult hit)) return false;

        long now = System.currentTimeMillis();
        BlockPos placementPos = hit.getBlockPos().offset(hit.getSide());
        Direction side = hit.getSide();
        String targetKey = hit.getBlockPos().asLong() + ":" + side.name();

        if (!targetKey.equals(currentTarget)) {
            currentTarget = targetKey;
            targetChangedAt = now;
            TRACKER.clear();
        }
        if (CONFIG.smartTargetCheck && now - targetChangedAt < CONFIG.responseDelayMs) return false;
        if (clientTick - lastPlaceTick < CONFIG.delayTicks) return false;
        if (now < nextAllowedPlaceMs) return false;
        if (CONFIG.preventGhostSpam && TRACKER.isPending(placementPos, side, now, CONFIG.confirmTimeoutMs)) return false;

        lastPlaceTick = clientTick;
        if (CONFIG.preventGhostSpam) TRACKER.mark(placementPos, side, now);

        int cps = CONFIG.targetCps;
        if (CONFIG.randomizeCps) cps = Math.max(1, Math.min(20, cps + ThreadLocalRandom.current().nextInt(-2, 3)));
        nextAllowedPlaceMs = now + Math.max(50L, 1000L / cps);
        return true;
    }

    public static void onServerBlockUpdate(BlockPos pos) {
        TRACKER.confirm(pos);
    }

    private static void renderHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!CONFIG.showHudText || client.player == null || client.options.hudHidden) return;
        String label = "SpeedBuild " + (enabled ? "ON" : "OFF");
        int color = enabled ? 0xFF55E6A5 : 0xFF9AA0AA;
        int x = 8, y = 8;
        context.fill(x - 4, y - 3, x + client.textRenderer.getWidth(label) + 7, y + 13, 0xB812141A);
        context.fill(x - 4, y - 3, x - 2, y + 13, enabled ? 0xFF55E6A5 : 0xFF656B78);
        context.drawTextWithShadow(client.textRenderer, label, x, y, color);
    }

    static void setEnabledFromMenu(boolean value) {
        enabled = value;
        TRACKER.clear();
        MinecraftClient client = MinecraftClient.getInstance();
        if (CONFIG.showActionBarOnToggle && client.player != null) {
            client.player.sendMessage(Text.literal("SpeedBuild: " + (enabled ? "§aON" : "§cOFF")), true);
        }
    }

    static void saveConfig() {
        CONFIG.save();
    }
}
