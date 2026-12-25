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
import net.minecraft.util.MovingObjectPosition;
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

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        config = new Configuration(event.getSuggestedConfigurationFile());
        config.load();
        enabled = config.get("General", "enabled", false).getBoolean(false);
        targetCps = config.get("General", "targetCps", 12, 1, 100).getInt(12);
        responseDelayMs = config.get("General", "responseDelayMs", 0, 0, 100).getInt(0);
        placementDelayTicks = config.get("General", "placementDelayTicks", 0, 0, 4).getInt(0);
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

        MovingObjectPosition hit = mc.objectMouseOver;
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;
        if (mc.playerController.onPlayerRightClick(mc.thePlayer, mc.theWorld, mc.thePlayer.getHeldItem(),
                hit.getBlockPos(), hit.sideHit, hit.hitVec)) {
            mc.thePlayer.swingItem();
            lastPlacementTick = tickCounter;
            nextPlaceAt = now + interval;
        }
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

    public static void setEnabled(boolean value) { enabled = value; }
    public static void setTargetCps(int value) { targetCps = Math.max(1, Math.min(100, value)); }
    public static void setResponseDelayMs(int value) { responseDelayMs = Math.max(0, Math.min(100, value)); }
    public static void setPlacementDelayTicks(int value) { placementDelayTicks = Math.max(0, Math.min(4, value)); }
    public static void setRandomCps(boolean value) { randomCps = value; }

    public static void saveSettings() {
        if (config == null) return;
        config.get("General", "enabled", false).set(enabled);
        config.get("General", "targetCps", 12, 1, 100).set(targetCps);
        config.get("General", "responseDelayMs", 0, 0, 100).set(responseDelayMs);
        config.get("General", "placementDelayTicks", 0, 0, 4).set(placementDelayTicks);
        config.get("General", "randomCps", false).set(randomCps);
        config.save();
    }
}
