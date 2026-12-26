package dev.dragon.fastbuilder;

import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

@Mod(modid = FastBuilder.MODID, name = "Dragon Speed Placer", version = "1.0.0", clientSideOnly = true, acceptableRemoteVersions = "*")
public class FastBuilder {
    public static final String MODID = "fastbuilder";
    private static KeyBinding toggleKey;
    private static KeyBinding menuKey;
    private static Configuration config;
    private static boolean enabled = false;
    private static long nextPlaceAt = 0L;
    private static int targetCps = 12;
    private static int responseDelayMs = 0;
    private static int placementDelayTicks = 0;
    private static int tickCounter = 0;
    private static int lastPlacementTick = -1000;

    // Height is captured when the builder is enabled and kept for the whole bridge.
    private static int bridgeY = Integer.MIN_VALUE;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        config = new Configuration(event.getSuggestedConfigurationFile());
        config.load();
        enabled = config.get("General", "enabled", false).getBoolean(false);
        targetCps = clamp(config.get("General", "targetCps", 12).getInt(12), 1, 30);
        responseDelayMs = clamp(config.get("General", "responseDelayMs", 0).getInt(0), 0, 100);
        placementDelayTicks = clamp(config.get("General", "placementDelayTicks", 0).getInt(0), 0, 4);
        saveSettings();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        toggleKey = new KeyBinding("key.fastbuilder.toggle", Keyboard.KEY_R, "key.categories.fastbuilder");
        menuKey = new KeyBinding("key.fastbuilder.menu", Keyboard.KEY_RSHIFT, "key.categories.fastbuilder");
        ClientRegistry.registerKeyBinding(toggleKey);
        ClientRegistry.registerKeyBinding(menuKey);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) return;

        while (toggleKey.isPressed()) {
            enabled = !enabled;
            bridgeY = enabled ? MathHelper.floor_double(mc.thePlayer.posY) - 1 : Integer.MIN_VALUE;
            nextPlaceAt = 0L;
            saveSettings();
            mc.thePlayer.addChatMessage(new net.minecraft.util.ChatComponentText(
                    "Dragon Speed Placer: " + (enabled ? "§aON" : "§cOFF")));
        }
        while (menuKey.isPressed()) {
            if (mc.currentScreen == null) mc.displayGuiScreen(new FastBuilderScreen());
        }

        if (!enabled || mc.currentScreen != null || !Mouse.isButtonDown(1)) return;
        if (mc.thePlayer.isUsingItem() || !(mc.thePlayer.getHeldItem() != null
                && mc.thePlayer.getHeldItem().getItem() instanceof ItemBlock)) return;

        long now = System.currentTimeMillis();
        int cps = clamp(targetCps, 1, 30);
        long interval = Math.max((1000L + cps - 1L) / cps, responseDelayMs);
        if (now < nextPlaceAt) return;
        if (placementDelayTicks > 0 && tickCounter - lastPlacementTick < placementDelayTicks) return;

        if (tryPlaceHorizontal(mc)) {
            lastPlacementTick = tickCounter;
            nextPlaceAt = now + interval;
        }
    }

    /**
     * Uses only the block face actually hit by the player's crosshair.
     * The clicked support block must be on bridgeY; the click vector is the
     * real ray-trace hit vector, never a synthesized position.
     */
    private boolean tryPlaceHorizontal(Minecraft mc) {
        MovingObjectPosition hit = mc.objectMouseOver;
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return false;
        if (hit.getBlockPos() == null || hit.hitVec == null || hit.sideHit == null) return false;
        if (hit.sideHit == EnumFacing.UP || hit.sideHit == EnumFacing.DOWN) return false;

        if (bridgeY == Integer.MIN_VALUE) {
            bridgeY = MathHelper.floor_double(mc.thePlayer.posY) - 1;
        }

        // The real clicked block is the support. Do not invent a replacement
        // support position at bridgeY when the crosshair hit another height.
        BlockPos support = hit.getBlockPos();
        if (support.getY() != bridgeY) return false;

        EnumFacing direction = hit.sideHit;
        BlockPos target = support.offset(direction);
        if (target.getY() != bridgeY) return false;

        if (!mc.theWorld.isAirBlock(target)
                && !mc.theWorld.getBlockState(target).getBlock().isReplaceable(mc.theWorld, target)) {
            return false;
        }

        if (mc.theWorld.isAirBlock(support)) return false;
        if (!mc.theWorld.getBlockState(support).getBlock().isSideSolid(mc.theWorld, support, direction)) {
            return false;
        }

        // Use the actual crosshair intersection point on the clicked face.
        Vec3 clickVec = hit.hitVec;
        double reach = mc.playerController.getBlockReachDistance();
        if (mc.thePlayer.getPositionEyes(1.0F).distanceTo(clickVec) > reach) return false;

        if (mc.playerController.onPlayerRightClick(
                mc.thePlayer, mc.theWorld, mc.thePlayer.getHeldItem(), support, direction, clickVec)) {
            mc.thePlayer.swingItem();
            return true;
        }
        return false;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) tickCounter++;
    }

    public static boolean isEnabled() { return enabled; }
    public static int getTargetCps() { return targetCps; }
    public static int getResponseDelayMs() { return responseDelayMs; }
    public static int getPlacementDelayTicks() { return placementDelayTicks; }

    public static void setEnabled(boolean value) {
        enabled = value;
        Minecraft mc = Minecraft.getMinecraft();
        if (value && mc.thePlayer != null) {
            bridgeY = MathHelper.floor_double(mc.thePlayer.posY) - 1;
        } else if (!value) {
            bridgeY = Integer.MIN_VALUE;
        }
    }

    public static void setTargetCps(int value) { targetCps = clamp(value, 1, 30); }
    public static void setResponseDelayMs(int value) { responseDelayMs = clamp(value, 0, 100); }
    public static void setPlacementDelayTicks(int value) { placementDelayTicks = clamp(value, 0, 4); }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static void saveSettings() {
        if (config == null) return;
        targetCps = clamp(targetCps, 1, 30);
        responseDelayMs = clamp(responseDelayMs, 0, 100);
        placementDelayTicks = clamp(placementDelayTicks, 0, 4);
        config.get("General", "enabled", false).set(enabled);
        config.get("General", "targetCps", 12).set(targetCps);
        config.get("General", "responseDelayMs", 0).set(responseDelayMs);
        config.get("General", "placementDelayTicks", 0).set(placementDelayTicks);
        config.save();
    }
}