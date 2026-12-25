package dev.dragon.fastbuilder;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;

import java.io.IOException;

public class FastBuilderScreen extends GuiScreen {
    private int slider = -1;
    private boolean dragging = false;

    @Override
    public void initGui() {
        buttonList.clear();
        int x = width / 2 - 110;
        int y = height / 2 - 75;
        buttonList.add(new GuiButton(0, x, y, 220, 20, "Fast Builder: " + (FastBuilder.isEnabled() ? "ON" : "OFF")));
        buttonList.add(new GuiButton(1, x, y + 28, 220, 20, "Target CPS: " + FastBuilder.getTargetCps()));
        buttonList.add(new GuiButton(2, x, y + 56, 220, 20, "Response Delay: " + FastBuilder.getResponseDelayMs() + " ms"));
        buttonList.add(new GuiButton(3, x, y + 84, 220, 20, "Placement Delay: " + FastBuilder.getPlacementDelayTicks() + " ticks"));
        buttonList.add(new GuiButton(4, x, y + 112, 220, 20, "Random CPS: " + (FastBuilder.isRandomCps() ? "ON" : "OFF")));
        buttonList.add(new GuiButton(5, x, y + 140, 220, 20, "Done"));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) FastBuilder.setEnabled(!FastBuilder.isEnabled());
        if (button.id == 1) FastBuilder.setTargetCps(FastBuilder.getTargetCps() >= 100 ? 1 : FastBuilder.getTargetCps() + 1);
        if (button.id == 2) FastBuilder.setResponseDelayMs(FastBuilder.getResponseDelayMs() >= 100 ? 0 : FastBuilder.getResponseDelayMs() + 1);
        if (button.id == 3) FastBuilder.setPlacementDelayTicks(FastBuilder.getPlacementDelayTicks() >= 4 ? 0 : FastBuilder.getPlacementDelayTicks() + 1);
        if (button.id == 4) FastBuilder.setRandomCps(!FastBuilder.isRandomCps());
        if (button.id == 5) mc.displayGuiScreen(null);
        initGui();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "FAST BUILDER", width / 2, height / 2 - 105, 0xFFFFFF);
        drawCenteredString(fontRendererObj, "Forge 1.8.9  |  Hold right mouse button to build", width / 2, height / 2 + 88, 0xAABBDD);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
