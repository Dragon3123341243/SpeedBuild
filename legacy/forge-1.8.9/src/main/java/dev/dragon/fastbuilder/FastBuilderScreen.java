package dev.dragon.fastbuilder;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;

public class FastBuilderScreen extends GuiScreen {
    private static final int WIDTH = 220;

    @Override
    public void initGui() {
        buttonList.clear();
        int left = width / 2 - WIDTH / 2;
        int y = height / 2 - 72;
        buttonList.add(new GuiButton(0, left, y, WIDTH, 20, enabledText()));
        buttonList.add(new GuiButton(1, left, y + 24, 106, 20, "Delay: " + FastBuilderConfig.delayTicks + " ticks"));
        buttonList.add(new GuiButton(2, left + 110, y + 24, 106, 20, "CPS: " + FastBuilderConfig.targetCps));
        buttonList.add(new GuiButton(3, left, y + 48, 106, 20, "Response: " + FastBuilderConfig.responseDelayMs + " ms"));
        buttonList.add(new GuiButton(4, left + 110, y + 48, 106, 20, "Timeout: " + FastBuilderConfig.antiGhostTimeoutMs + " ms"));
        buttonList.add(new GuiButton(5, left, y + 72, 106, 20, "Smart: " + onOff(FastBuilderConfig.smartCheck)));
        buttonList.add(new GuiButton(6, left + 110, y + 72, 106, 20, "Random CPS: " + onOff(FastBuilderConfig.randomCps)));
        buttonList.add(new GuiButton(7, left, y + 96, WIDTH, 20, "Done"));
    }

    private String enabledText() {
        return "Fast Builder: " + onOff(FastBuilderConfig.enabled) + " (click to toggle)";
    }

    private String onOff(boolean value) {
        return value ? "ON" : "OFF";
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case 0: FastBuilderConfig.enabled = !FastBuilderConfig.enabled; break;
            case 1: FastBuilderConfig.delayTicks = (FastBuilderConfig.delayTicks + 1) % 5; break;
            case 2: FastBuilderConfig.targetCps = FastBuilderConfig.targetCps >= 100 ? 1 : FastBuilderConfig.targetCps + 1; break;
            case 3: FastBuilderConfig.responseDelayMs = FastBuilderConfig.responseDelayMs >= 100 ? 0 : FastBuilderConfig.responseDelayMs + 5; break;
            case 4: FastBuilderConfig.antiGhostTimeoutMs = FastBuilderConfig.antiGhostTimeoutMs >= 1000 ? 0 : FastBuilderConfig.antiGhostTimeoutMs + 50; break;
            case 5: FastBuilderConfig.smartCheck = !FastBuilderConfig.smartCheck; break;
            case 6: FastBuilderConfig.randomCps = !FastBuilderConfig.randomCps; break;
            case 7: mc.displayGuiScreen(null); return;
        }
        FastBuilderConfig.save();
        initGui();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "Fast Builder — Forge 1.8.9", width / 2, height / 2 - 100, 0xFFFFFF);
        drawCenteredString(fontRendererObj, "Hold right mouse button with a block in hand to build.", width / 2, height / 2 + 54, 0xAAAAAA);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
