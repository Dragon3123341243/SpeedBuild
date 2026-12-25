package dev.dragon.fastbuilder;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;

public class FastBuilderScreen extends GuiScreen {
    private static final int SLIDER_WIDTH = 200;
    private int draggingSlider = -1;

    @Override
    public void initGui() {
        buttonList.clear();
        int y = height / 2 + 55;
        buttonList.add(new GuiButton(0, width / 2 - 154, y, 100, 20,
                "Builder: " + (FastBuilder.isEnabled() ? "ON" : "OFF")));
        buttonList.add(new GuiButton(1, width / 2 - 50, y, 100, 20,
                "Random CPS: " + (FastBuilder.isRandomCps() ? "ON" : "OFF")));
        buttonList.add(new GuiButton(2, width / 2 + 54, y, 100, 20, "Done"));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) FastBuilder.setEnabled(!FastBuilder.isEnabled());
        if (button.id == 1) FastBuilder.setRandomCps(!FastBuilder.isRandomCps());
        if (button.id == 2) {
            FastBuilder.saveSettings();
            mc.displayGuiScreen(null);
            return;
        }
        FastBuilder.saveSettings();
        initGui();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "FAST BUILDER", width / 2, height / 2 - 105, 0xFFFFFF);
        drawCenteredString(fontRendererObj, "Forge 1.8.9  |  Hold right mouse button to build",
                width / 2, height / 2 - 87, 0xAABBDD);

        int left = width / 2 - SLIDER_WIDTH / 2;
        drawSlider(left, height / 2 - 55, "Target CPS", FastBuilder.getTargetCps(), 1, 100);
        drawSlider(left, height / 2 - 5, "Response delay", FastBuilder.getResponseDelayMs(), 0, 100);
        drawSlider(left, height / 2 + 45, "Placement delay (ticks)", FastBuilder.getPlacementDelayTicks(), 0, 4);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawSlider(int left, int y, String label, int value, int min, int max) {
        fontRendererObj.drawString(label + ": " + value, left, y - 13, 0xFFFFFF);
        drawRect(left, y + 3, left + SLIDER_WIDTH, y + 7, 0xFF555555);
        int knobX = left + (int)((value - min) * (SLIDER_WIDTH - 6.0D) / (max - min)) + 3;
        drawRect(knobX - 3, y, knobX + 3, y + 10, 0xFF55AAFF);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0) {
            int left = width / 2 - SLIDER_WIDTH / 2;
            int[] sliderYs = {height / 2 - 55, height / 2 - 5, height / 2 + 45};
            for (int i = 0; i < sliderYs.length; i++) {
                if (mouseX >= left - 4 && mouseX <= left + SLIDER_WIDTH + 4
                        && mouseY >= sliderYs[i] - 3 && mouseY <= sliderYs[i] + 13) {
                    draggingSlider = i;
                    updateSlider(mouseX);
                    return;
                }
            }
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (draggingSlider >= 0 && clickedMouseButton == 0) updateSlider(mouseX);
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (draggingSlider >= 0) {
            draggingSlider = -1;
            FastBuilder.saveSettings();
        }
        super.mouseReleased(mouseX, mouseY, state);
    }

    private void updateSlider(int mouseX) {
        int left = width / 2 - SLIDER_WIDTH / 2;
        double amount = Math.max(0.0D, Math.min(1.0D, (mouseX - left) / (double)SLIDER_WIDTH));
        if (draggingSlider == 0) {
            FastBuilder.setTargetCps(1 + (int)Math.round(amount * 99));
        } else if (draggingSlider == 1) {
            FastBuilder.setResponseDelayMs((int)Math.round(amount * 100));
        } else if (draggingSlider == 2) {
            FastBuilder.setPlacementDelayTicks((int)Math.round(amount * 4));
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
