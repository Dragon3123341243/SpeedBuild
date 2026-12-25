package dev.dragon.speedbuild;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class SpeedBuildScreen extends Screen {
    private static final int WIDTH = 326, HEIGHT = 270;
    private int left, top;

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
        context.fill(left + 1, top + 1, left + WIDTH - 1, top + 42, 0xFF1B202B);
        context.fill(left + 16, top + 41, left + WIDTH - 16, top + 42, 0xFF343C4D);

        context.drawTextWithShadow(textRenderer, "SPEEDBUILD", left + 18, top + 13, 0xFFF2F5FA);
        context.drawTextWithShadow(textRenderer, "CLIENT SETTINGS  /  BEDWARS", left + 18, top + 27, 0xFF8F9AAF);

        row(context, top + 55, "SpeedBuild", isEnabledLabel(), SpeedBuildClient.isEnabled() ? 0xFF1E765B : 0xFF343B49, mouseX, mouseY);
        row(context, top + 91, "Placement delay", SpeedBuildClient.CONFIG.delayTicks + " tick", 0xFF252B37, mouseX, mouseY);
        row(context, top + 125, "Target CPS", SpeedBuildClient.CONFIG.targetCps + (SpeedBuildClient.CONFIG.randomizeCps ? " ±2" : ""), 0xFF252B37, mouseX, mouseY);
        row(context, top + 159, "Response delay", SpeedBuildClient.CONFIG.responseDelayMs + " ms", 0xFF252B37, mouseX, mouseY);
        row(context, top + 193, "Anti-Ghost timeout", SpeedBuildClient.CONFIG.confirmTimeoutMs + " ms", 0xFF252B37, mouseX, mouseY);

        context.drawTextWithShadow(textRenderer, "SMART TARGET  " + (SpeedBuildClient.CONFIG.smartTargetCheck ? "ON" : "OFF"),
                left + 18, top + 231, SpeedBuildClient.CONFIG.smartTargetCheck ? 0xFF55E6A5 : 0xFF9AA0AA);
        context.drawTextWithShadow(textRenderer, "RANDOM CPS  " + (SpeedBuildClient.CONFIG.randomizeCps ? "ON" : "OFF"),
                left + 174, top + 231, SpeedBuildClient.CONFIG.randomizeCps ? 0xFF55E6A5 : 0xFF9AA0AA);
        context.drawTextWithShadow(textRenderer, "Click rows to adjust  •  ESC to close", left + 18, top + 252, 0xFF747F91);
        super.render(context, mouseX, mouseY, delta);
    }

    private String isEnabledLabel() {
        return SpeedBuildClient.isEnabled() ? "ON" : "OFF";
    }

    private void row(DrawContext context, int y, String name, String value, int accent, int mouseX, int mouseY) {
        int fill = mouseX >= left + 14 && mouseX <= left + WIDTH - 14 && mouseY >= y && mouseY <= y + 27
                ? 0xFF30394A : 0xFF222833;
        context.fill(left + 14, y, left + WIDTH - 14, y + 27, fill);
        context.fill(left + 14, y, left + 17, y + 27, accent);
        context.drawTextWithShadow(textRenderer, name, left + 25, y + 9, 0xFFE0E5EE);
        int valueWidth = textRenderer.getWidth(value);
        context.drawTextWithShadow(textRenderer, value, left + WIDTH - 25 - valueWidth, y + 9, 0xFFB7C2D4);
        context.drawTextWithShadow(textRenderer, "‹   ›", left + WIDTH - 69, y + 9, 0xFF7F8DA3);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        if (button != 0) return super.mouseClicked(click, doubled);
        if (mouseX < left + 14 || mouseX > left + WIDTH - 14) return super.mouseClicked(click, doubled);
        int y = (int) mouseY - top;

        if (y >= 55 && y <= 82) {
            SpeedBuildClient.setEnabledFromMenu(!SpeedBuildClient.isEnabled());
        } else if (y >= 91 && y <= 118) {
            SpeedBuildClient.CONFIG.delayTicks = step(SpeedBuildClient.CONFIG.delayTicks, 0, 4, mouseX, 1);
        } else if (y >= 125 && y <= 152) {
            SpeedBuildClient.CONFIG.targetCps = step(SpeedBuildClient.CONFIG.targetCps, 1, 20, mouseX, 1);
        } else if (y >= 159 && y <= 186) {
            SpeedBuildClient.CONFIG.responseDelayMs = step(SpeedBuildClient.CONFIG.responseDelayMs, 0, 80, mouseX, 5);
        } else if (y >= 193 && y <= 220) {
            SpeedBuildClient.CONFIG.confirmTimeoutMs = step(SpeedBuildClient.CONFIG.confirmTimeoutMs, 50, 1000, mouseX, 25);
        } else if (y >= 226 && y <= 248) {
            if (mouseX < left + WIDTH / 2) SpeedBuildClient.CONFIG.smartTargetCheck = !SpeedBuildClient.CONFIG.smartTargetCheck;
            else SpeedBuildClient.CONFIG.randomizeCps = !SpeedBuildClient.CONFIG.randomizeCps;
        } else {
            return super.mouseClicked(click, doubled);
        }
        SpeedBuildClient.saveConfig();
        return true;
    }

    private int step(int value, int min, int max, double mouseX, int amount) {
        int next = mouseX >= left + WIDTH - 82 ? value + amount : value - amount;
        if (next > max) return min;
        if (next < min) return max;
        return next;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
