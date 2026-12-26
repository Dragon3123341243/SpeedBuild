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

@Mod(modid = FastBuilder.MODID, name = "Fast Builder", version = "1.0.0", clientSideOnly = true, acceptableRemoteVersions = "*")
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
    private static boolean randomCps = false;

    // Height is captured when the builder is enabled and kept for the whole bridge.
    private static int bridgeY = Integer.MIN_VALUE;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        config = new Configuration(event.getSuggestedConfigurationFile());
        config.load();
        enabled = config.get("General", "enabled", false).getBoolean(false);
        targetCps = config.get("General", "targetCps", "12").getInt(12);
        responseDelayMs = config.get("General", "responseDelayMs", "0").getInt(0);
        placementDelayTicks = config.get("General", "placementDelayTicks", "0").getInt(0);
        randomCps = config.get("General", "randomCps", false).getBoolean(false);
        config.save();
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
                    "Fast Builder: " + (enabled ? "§aON" : "§cOFF")));
        }
        while (menuKey.isPressed()) {
            if (mc.currentScreen == null) mc.displayGuiScreen(new FastBuilderScreen());
        }

        if (!enabled || mc.currentScreen != null || !Mouse.isButtonDown(1)) return;
        if (mc.thePlayer.isUsingItem() || !(mc.thePlayer.getHeldItem() != null
                && mc.thePlayer.getHeldItem().getItem() instanceof ItemBlock)) return;

        long now = System.currentTimeMillis();
        int cps = targetCps;
        if (randomCps) cps = Math.max(1, Math.min(100, cps + (int)(Math.random() * 5) - 2));
        long interval = Math.max((1000L + cps - 1L) / cps, responseDelayMs);
        if (now < nextPlaceAt) return;
        if (placementDelayTicks > 0 && tickCounter - lastPlacementTick < placementDelayTicks) return;

        if (tryPlaceHorizontal(mc)) {
            lastPlacementTick = tickCounter;
            nextPlaceAt = now + interval;
        }
    }

    /**
     * Places only into the fixed bridge layer. The clicked face must be horizontal;
     * the support block is resolved at bridgeY so a higher/lower crosshair hit
     * cannot make the bridge climb.
     */
    private boolean tryPlaceHorizontal(Minecraft mc) {
        MovingObjectPosition hit = mc.objectMouseOver;
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return false;
        if (hit.sideHit == EnumFacing.UP || hit.sideHit == EnumFacing.DOWN) return false;

        if (bridgeY == Integer.MIN_VALUE) {
            bridgeY = MathHelper.floor_double(mc.thePlayer.posY) - 1;
        }

        BlockPos hitPos = hit.getBlockPos();
        EnumFacing direction = hit.sideHit;
        BlockPos target = new BlockPos(
                hitPos.getX() + direction.getFrontOffsetX(),
                bridgeY,
                hitPos.getZ() + direction.getFrontOffsetZ());

        if (!mc.theWorld.isAirBlock(target)
                && !mc.theWorld.getBlockState(target).getBlock().isReplaceable(mc.theWorld, target)) {
            return false;
        }

        // Resolve the support at the same fixed Y, and click its face toward target.
        BlockPos support = new BlockPos(
                target.getX() - direction.getFrontOffsetX(),
                bridgeY,
                target.getZ() - direction.getFrontOffsetZ());

        if (mc.theWorld.isAirBlock(support)) return false;
        if (!mc.theWorld.getBlockState(support).getBlock().isSideSolid(mc.theWorld, support, direction)) {
            return false;
        }

        Vec3 clickVec = new Vec3(
                support.getX() + 0.5D + direction.getFrontOffsetX() * 0.5D,
                support.getY() + 0.5D + direction.getFrontOffsetY() * 0.5D,
                support.getZ() + 0.5D + direction.getFrontOffsetZ() * 0.5D);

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
    public static boolean isRandomCps() { return randomCps; }

    public static void setEnabled(boolean value) {
        enabled = value;
        Minecraft mc = Minecraft.getMinecraft();
        if (value && mc.thePlayer != null) {
            bridgeY = MathHelper.floor_double(mc.thePlayer.posY) - 1;
        } else if (!value) {
            bridgeY = Integer.MIN_VALUE;
        }
    }
    public static void setTargetCps(int value) { targetCps = Math.max(1, Math.min(100, value)); }
    public static void setResponseDelayMs(int value) { responseDelayMs = Math.max(0, Math.min(100, value)); }
    public static void setPlacementDelayTicks(int value) { placementDelayTicks = Math.max(0, Math.min(4, value)); }
    public static void setRandomCps(boolean value) { randomCps = value; }

    public static void saveSettings() {
        if (config == null) return;
        config.get("General", "enabled", false).set(enabled);
        config.get("General", "targetCps", "12").set(targetCps);
        config.get("General", "responseDelayMs", "0").set(responseDelayMs);
        config.get("General", "placementDelayTicks", "0").set(placementDelayTicks);
        config.get("General", "randomCps", false).set(randomCps);
        config.save();
    }
}
