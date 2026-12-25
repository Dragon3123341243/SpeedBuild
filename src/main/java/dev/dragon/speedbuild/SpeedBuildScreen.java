package dev.dragon.speedbuild;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class SpeedBuildScreen extends Screen {
    private static final int WIDTH = 340, HEIGHT = 342;
    private static final int TRACK_LEFT = 25, TRACK_RIGHT = WIDTH - 25;
    private int left, top;
    private int draggingSlider = -1;

    public SpeedBuildScreen() {
        super(Text.literal("SpeedBuild"));
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x66060910);
        context.fill(left - 1, top - 1, left + WIDTH + 1, top + HEIGHT + 1, 0xAA65718B);
        context.fill(left, top, left + WIDTH, top + HEIGHT, 0xE812141A);
        context.fill(left + 1, top + 1, left + WIDTH - 1, top + 43, 0xFF1B202B);
        context.fill(left + 16, top + 42, left + WIDTH - 16, top + 43, 0xFF343C4D);

        context.drawTextWithShadow(textRenderer, "SPEEDBUILD", left + 18, top + 12, 0xFFF2F5FA);
        context.drawTextWithShadow(textRenderer, "BEDWARS  /  PLACEMENT CONTROL", left + 18, top + 27, 0xFF8F9AAF);

        row(context, mouseX, mouseY, 0, 55, "SpeedBuild", isEnabledLabel(),
                SpeedBuildClient.isEnabled() ? 0xFF1E765B : 0xFF343B49);

        slider(context, mouseX, mouseY, 1, 96, "Placement Delay", SpeedBuildClient.CONFIG.delayTicks,
                0, 4, " ticks");
        slider(context, mouseX, mouseY, 2, 151, "Target CPS", SpeedBuildClient.CONFIG.targetCps,
                1, 100, " CPS");
        slider(context, mouseX, mouseY, 3, 206, "Response Delay", SpeedBuildClient.CONFIG.responseDelayMs,
                0, 100, " ms");
        slider(context, mouseX, mouseY, 4, 261, "Anti-Ghost Timeout", SpeedBuildClient.CONFIG.confirmTimeoutMs,
                0, 1000, " ms");

        context.drawTextWithShadow(textRenderer, "SMART CHECK  " + (SpeedBuildClient.CONFIG.smartTargetCheck ? "ON" : "OFF"),
                left + 18, top + 319, SpeedBuildClient.CONFIG.smartTargetCheck ? 0xFF55E6A5 : 0xFF9AA0AA);
        context.drawTextWithShadow(textRenderer, "RANDOM CPS  " + (SpeedBuildClient.CONFIG.randomizeCps ? "ON" : "OFF"),
                left + 185, top + 319, SpeedBuildClient.CONFIG.randomizeCps ? 0xFF55E6A5 : 0xFF9AA0AA);
        super.render(context, mouseX, mouseY, delta);
    }

    private String isEnabledLabel() {
        return SpeedBuildClient.isEnabled() ? "ON" : "OFF";
    }

    private void row(DrawContext context, int mouseX, int mouseY, int index, int y, String name, String value, int accent) {
        int fill = mouseX >= left + 14 && mouseX <= left + WIDTH - 14 && mouseY >= top + y && mouseY <= top + y + 27
                ? 0xFF30394A : 0xFF222833;
        context.fill(left + 14, top + y, left + WIDTH - 14, top + y + 27, fill);
        context.fill(left + 14, top + y, left + 17, top + y + 27, accent);
        context.drawTextWithShadow(textRenderer, name, left + 25, top + y + 9, 0xFFE0E5EE);
        int valueWidth = textRenderer.getWidth(value);
        context.drawTextWithShadow(textRenderer, value, left + WIDTH - 25 - valueWidth, top + y + 9, 0xFFB7C2D4);
    }

    private void slider(DrawContext context, int mouseX, int mouseY, int index, int y,
                        String name, int value, int min, int max, String suffix) {
        context.drawTextWithShadow(textRenderer, name, left + 18, top + y, 0xFFE0E5EE);
        String display = value + suffix;
        int valueWidth = textRenderer.getWidth(display);
        context.drawTextWithShadow(textRenderer, display, left + WIDTH - 18 - valueWidth, top + y, 0xFFB7C2D4);

        int x1 = left + TRACK_LEFT;
        int x2 = left + TRACK_RIGHT;
        int trackY = top + y + 25;
        int knobX = x1 + Math.round((x2 - x1) * ((value - min) / (float) (max - min)));
        context.fill(x1, trackY - 2, x2, trackY + 2, 0xFF394252);
        context.fill(x1, trackY - 2, knobX, trackY + 2, 0xFF55CFA0);
        context.fill(knobX - 4, trackY - 5, knobX + 5, trackY + 6, 0xFFEAFBF4);
        if (mouseY >= top + y - 5 && mouseY <= trackY + 8 && mouseX >= x1 - 5 && mouseX <= x2 + 5) {
            context.fill(x1, trackY - 2, x2, trackY + 2, 0xFF46536A);
            context.fill(x1, trackY - 2, knobX, trackY + 2, 0xFF55CFA0);
            context.fill(knobX - 4, trackY - 5, knobX + 5, trackY + 6, 0xFFFFFFFF);
        }
    }

    private int sliderValue(int slider, double mouseX) {
        int min = switch (slider) { case 1 -> 0; case 2 -> 1; case 3 -> 0; default -> 0; };
        int max = switch (slider) { case 1 -> 4; case 2 -> 100; case 3 -> 100; default -> 1000; };
        int x1 = left + TRACK_LEFT;
        int x2 = left + TRACK_RIGHT;
        double fraction = Math.max(0.0, Math.min(1.0, (mouseX - x1) / (double) (x2 - x1)));
        return min + (int) Math.round(fraction * (max - min));
    }

    private void setSlider(int slider, double mouseX) {
        int value = sliderValue(slider, mouseX);
        switch (slider) {
            case 1 -> SpeedBuildClient.CONFIG.delayTicks = value;
            case 2 -> SpeedBuildClient.CONFIG.targetCps = value;
            case 3 -> SpeedBuildClient.CONFIG.responseDelayMs = value;
            case 4 -> SpeedBuildClient.CONFIG.confirmTimeoutMs = value;
        }
        SpeedBuildClient.saveConfig();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return super.mouseClicked(click, doubled);
        double mouseX = click.x();
        double mouseY = click.y();
        int y = (int) mouseY - top;

        if (mouseX >= left + 14 && mouseX <= left + WIDTH - 14 && y >= 55 && y <= 82) {
            SpeedBuildClient.setEnabledFromMenu(!SpeedBuildClient.isEnabled());
            return true;
        }

        int[] sliderRows = {96, 151, 206, 261};
        for (int i = 0; i < sliderRows.length; i++) {
            int rowY = sliderRows[i];
            if (y >= rowY - 5 && y <= rowY + 38
                    && mouseX >= left + TRACK_LEFT - 5 && mouseX <= left + TRACK_RIGHT + 5) {
                draggingSlider = i + 1;
                setSlider(draggingSlider, mouseX);
                return true;
            }
        }

        if (y >= 308 && y <= 335) {
            if (mouseX < left + WIDTH / 2) SpeedBuildClient.CONFIG.smartTargetCheck = !SpeedBuildClient.CONFIG.smartTargetCheck;
            else SpeedBuildClient.CONFIG.randomizeCps = !SpeedBuildClient.CONFIG.randomizeCps;
            SpeedBuildClient.saveConfig();
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingSlider != -1 && button == 0) {
            setSlider(draggingSlider, mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && draggingSlider != -1) {
            draggingSlider = -1;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
