package dev.dragon.speedbuild;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class SpeedBuildScreen extends Screen {
    private static final int PANEL_WIDTH = 330;
    private static final int BUTTON_WIDTH = 136;
    private int left;
    private int top;

    public SpeedBuildScreen() {
        super(Component.literal("Dragon Speed Placer"));
    }

    @Override
    protected void init() {
        left = (this.width - PANEL_WIDTH) / 2;
        top = (this.height - 300) / 2;
        int x1 = left + 20;
        int x2 = left + 174;
        int y = top + 58;

        addRenderableWidget(Button.builder(toggleLabel(), button -> {
            SpeedBuildClient.setEnabledFromMenu(!SpeedBuildClient.isEnabled());
            button.setMessage(toggleLabel());
        }).bounds(x1, y, 290, 22).build());

        addSettingRow(x1, x2, y + 36, "Placement delay", () -> SpeedBuildClient.CONFIG.delayTicks,
                value -> SpeedBuildClient.CONFIG.delayTicks = clamp(value, 0, 4), 1, " ticks");
        addSettingRow(x1, x2, y + 78, "Target CPS", () -> SpeedBuildClient.CONFIG.targetCps,
                value -> SpeedBuildClient.CONFIG.targetCps = clamp(value, 1, 30), 1, " CPS");
        addSettingRow(x1, x2, y + 120, "Response delay", () -> SpeedBuildClient.CONFIG.responseDelayMs,
                value -> SpeedBuildClient.CONFIG.responseDelayMs = clamp(value, 0, 100), 5, " ms");
        addSettingRow(x1, x2, y + 162, "Anti-ghost timeout", () -> SpeedBuildClient.CONFIG.confirmTimeoutMs,
                value -> SpeedBuildClient.CONFIG.confirmTimeoutMs = clamp(value, 0, 1000), 25, " ms");

        addRenderableWidget(Button.builder(smartLabel(), button -> {
            SpeedBuildClient.CONFIG.smartTargetCheck = !SpeedBuildClient.CONFIG.smartTargetCheck;
            SpeedBuildClient.saveConfig();
            button.setMessage(smartLabel());
        }).bounds(x1, y + 208, 290, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Close"), button -> onClose())
                .bounds(x1, y + 242, 290, 20).build());
    }

    private void addSettingRow(int x1, int x2, int y, String name,
                               java.util.function.IntSupplier getter,
                               java.util.function.IntConsumer setter, int step, String suffix) {
        addRenderableWidget(Button.builder(Component.literal("−"), button -> {
            setter.accept(getter.getAsInt() - step);
            SpeedBuildClient.saveConfig();
            rebuildWidgets();
        }).bounds(x1, y, 30, 20).build());

        addRenderableWidget(Button.builder(Component.literal("+"), button -> {
            setter.accept(getter.getAsInt() + step);
            SpeedBuildClient.saveConfig();
            rebuildWidgets();
        }).bounds(x2 + 106, y, 30, 20).build());
    }

    private void rebuildWidgets() {
        clearWidgets();
        init();
    }

    private Component toggleLabel() {
        return Component.literal("Dragon Speed Placer: " + (SpeedBuildClient.isEnabled() ? "ON" : "OFF"));
    }

    private Component smartLabel() {
        return Component.literal("Smart target check: " + (SpeedBuildClient.CONFIG.smartTargetCheck ? "ON" : "OFF"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        graphics.fill(0, 0, width, height, 0x99060910);
        graphics.fill(left - 1, top - 1, left + PANEL_WIDTH + 1, top + 300 + 1, 0xFF65718B);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 300, 0xF012141A);
        graphics.fill(left + 1, top + 1, left + PANEL_WIDTH - 1, top + 44, 0xFF1B202B);
        graphics.text(Minecraft.getInstance().font, "DRAGON SPEED PLACER", left + 18, top + 12, 0xFFF2F5FA);
        graphics.text(Minecraft.getInstance().font, "BEDWARS / PLACEMENT CONTROL", left + 18, top + 27, 0xFF8F9AAF);
        String[] names = {"Placement delay", "Target CPS", "Response delay", "Anti-ghost timeout"};
        int[] values = {SpeedBuildClient.CONFIG.delayTicks, SpeedBuildClient.CONFIG.targetCps,
                SpeedBuildClient.CONFIG.responseDelayMs, SpeedBuildClient.CONFIG.confirmTimeoutMs};
        String[] suffixes = {" ticks", " CPS", " ms", " ms"};
        for (int i = 0; i < names.length; i++) {
            int y = top + 94 + i * 42;
            graphics.text(Minecraft.getInstance().font, names[i], left + 22, y, 0xFFE0E5EE);
            graphics.text(Minecraft.getInstance().font, values[i] + suffixes[i], left + 218, y, 0xFFB7C2D4);
        }
        super.extractRenderState(graphics);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    @Override
    public boolean isPauseScreen() { return false; }
}