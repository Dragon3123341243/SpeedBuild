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
        LOGGER.info("Fast Builder initialized (default state: {})", enabled ? "ON" : "OFF");
    }

    private static void onClientTick(MinecraftClient client) {
        clientTick++;
        while (toggleKey.wasPressed()) setEnabledFromMenu(!enabled);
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
        return client.player.getMainHandStack().getItem() instanceof BlockItem;
    }

    /**
     * Lets vanilla perform the actual placement. SpeedBuild only gates the call;
     * it does not manufacture packets or bypass server-side placement checks.
     */
    public static boolean allowVanillaPlacement(MinecraftClient client) {
        if (!shouldHandle(client)) return true;
        if (!(client.crosshairTarget instanceof BlockHitResult hit)) return false;

        long now = System.currentTimeMillis();
        BlockPos placementPos = hit.getBlockPos().offset(hit.getSide());

        // Placement delay is an additional tick-based limiter (0 disables it).
        if (CONFIG.delayTicks > 0 && clientTick - lastPlaceTick < CONFIG.delayTicks) return false;

        // CPS and response delay are both minimum intervals. A zero response
        // delay means CPS alone controls pacing.
        int cps = CONFIG.targetCps;
        if (CONFIG.randomizeCps) {
            cps = Math.max(1, Math.min(100, cps + ThreadLocalRandom.current().nextInt(-2, 3)));
        }
        long cpsIntervalMs = (1000L + cps - 1L) / cps;
        long minimumIntervalMs = Math.max(cpsIntervalMs, CONFIG.responseDelayMs);
        if (now < nextAllowedPlaceMs) return false;

        // Keep pending destinations even when the player changes their aim.
        // This prevents rapid duplicate attempts at the same unconfirmed block.
        if (CONFIG.preventGhostSpam && CONFIG.smartTargetCheck
                && TRACKER.isPending(placementPos, hit.getSide(), now, CONFIG.confirmTimeoutMs)) return false;

        lastPlaceTick = clientTick;
        if (CONFIG.preventGhostSpam && CONFIG.smartTargetCheck && CONFIG.confirmTimeoutMs > 0)
            TRACKER.mark(placementPos, hit.getSide(), now);
        nextAllowedPlaceMs = now + minimumIntervalMs;
        return true;
    }

    public static void onServerBlockUpdate(BlockPos pos) {
        TRACKER.confirm(pos);
    }

    private static void renderHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!CONFIG.showHudText || client.player == null || client.options.hudHidden) return;
        String label = "Fast Builder " + (enabled ? "ON" : "OFF");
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
            client.player.sendMessage(Text.literal("Fast Builder: " + (enabled ? "§aON" : "§cOFF")), true);
        }
    }

    static void saveConfig() {
        CONFIG.save();
    }
}
