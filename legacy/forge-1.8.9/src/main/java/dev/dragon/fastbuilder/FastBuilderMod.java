package dev.dragon.fastbuilder;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import org.lwjgl.input.Keyboard;

@Mod(
    modid = FastBuilderMod.MODID,
    name = "Fast Builder",
    version = "1.0.0",
    acceptedMinecraftVersions = "[1.8.9]",
    clientSideOnly = true
)
public class FastBuilderMod {
    public static final String MODID = "fastbuilder";

    public static KeyBinding toggleKey;
    public static KeyBinding settingsKey;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        FastBuilderConfig.load();
        toggleKey = new KeyBinding("key.fastbuilder.toggle", Keyboard.KEY_R, "key.categories.fastbuilder");
        settingsKey = new KeyBinding("key.fastbuilder.settings", Keyboard.KEY_RSHIFT, "key.categories.fastbuilder");
        ClientRegistry.registerKeyBinding(toggleKey);
        ClientRegistry.registerKeyBinding(settingsKey);
        MinecraftForge.EVENT_BUS.register(new FastBuilderHandler());
    }

    public static void toggle() {
        FastBuilderConfig.enabled = !FastBuilderConfig.enabled;
        FastBuilderConfig.save();
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null) {
            mc.thePlayer.addChatMessage(new net.minecraft.util.ChatComponentText(
                "§8[§5Fast Builder§8] " + (FastBuilderConfig.enabled ? "§aON" : "§cOFF")
            ));
        }
    }
}
