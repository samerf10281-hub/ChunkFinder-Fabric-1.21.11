package com.example.chunkfinder;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class FinderScreen extends Screen {
    private static final int PANEL = 0xF20C1220;
    private static final int PANEL_LIGHT = 0xFF151F30;
    private static final int PANEL_DARK = 0xFF101827;
    private static final int ACCENT = 0xFF8B7CFF;
    private static final int TEXT = 0xFFE8ECF5;
    private static final int MUTED = 0xFF8995AA;
    private int left, top, panelWidth, panelHeight;

    public FinderScreen() { super(Component.literal("Kuro Visuals")); }

    @Override
    protected void init() {
        panelWidth = Math.min(560, width - 32);
        panelHeight = Math.min(360, height - 32);
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g, mouseX, mouseY, partialTick);
        g.fill(left, top, left + panelWidth, top + panelHeight, PANEL);
        g.fill(left, top, left + panelWidth, top + 3, ACCENT);
        g.fill(left, top, left + 116, top + panelHeight, PANEL_DARK);
        g.fill(left + 116, top + 52, left + 117, top + panelHeight - 18, 0xFF293449);

        g.drawString(font, "KURO", left + 18, top + 18, TEXT, false);
        g.drawString(font, "CLIENT", left + 18, top + 31, MUTED, false);
        g.fill(left + 14, top + 58, left + 102, top + 80, 0xFF292747);
        g.drawString(font, "Visuals", left + 26, top + 65, 0xFFCFC8FF, false);
        g.drawString(font, "Chunk Finder", left + 18, top + 96, MUTED, false);
        g.drawString(font, "Block ESP", left + 18, top + 116, MUTED, false);
        g.drawString(font, "CONFIG", left + 18, top + panelHeight - 38, MUTED, false);

        int cx = left + 136;
        g.drawString(font, "Visual modules", cx, top + 18, TEXT, false);
        g.drawString(font, "Toggle each feature directly from this panel", cx, top + 32, MUTED, false);

        int colW = (panelWidth - 166) / 2;
        int gap = 12;
        int rowY = top + 58;
        drawToggle(g, cx, rowY, colW, "Chunk Finder", "Find geode and activity clues", ChunkFinderClient.finderEnabled);
        drawToggle(g, cx + colW + gap, rowY, colW, "Block ESP", "Show outlines for selected blocks", ChunkFinderClient.espEnabled);
        drawToggle(g, cx, rowY + 58, colW, "Amethyst geodes", "Budding amethyst and clusters", ChunkFinderClient.geodes);
        drawToggle(g, cx + colW + gap, rowY + 58, colW, "Valuable ores", "Selected ore block outlines", ChunkFinderClient.ores);
        drawToggle(g, cx, rowY + 116, colW, "Base/activity clues", "Storage and workstation blocks", ChunkFinderClient.baseSignals);
        drawToggle(g, cx + colW + gap, rowY + 116, colW, "Utility blocks", "Lights, ladders and campfires", ChunkFinderClient.utility);

        int settingsY = rowY + 190;
        g.drawString(font, "SCAN SETTINGS", cx, settingsY, MUTED, false);
        drawStepper(g, cx, settingsY + 17, colW, "Scan radius", ChunkFinderClient.scanRadius + " blocks");
        drawStepper(g, cx + colW + gap, settingsY + 17, colW, "Sensitivity", ChunkFinderClient.sensitivity + "%");

        g.drawString(font, "Right Shift: open / close", left + 18, top + panelHeight - 20, MUTED, false);
        g.drawString(font, "Loaded chunks only • " + ChunkFinderClient.markCount() + " matches", cx, top + panelHeight - 20, MUTED, false);
        super.render(g, mouseX, mouseY, partialTick);
    }

    private void drawToggle(GuiGraphics g, int x, int y, int w, String title, String subtitle, boolean enabled) {
        g.fill(x, y, x + w, y + 49, PANEL_LIGHT);
        g.drawString(font, title, x + 10, y + 8, TEXT, false);
        g.drawString(font, subtitle, x + 10, y + 25, MUTED, false);
        int tx = x + w - 48;
        int color = enabled ? 0xFF5145A8 : 0xFF354155;
        g.fill(tx, y + 7, tx + 38, y + 25, color);
        int knobX = enabled ? tx + 23 : tx + 3;
        g.fill(knobX, y + 10, knobX + 12, y + 22, 0xFFF4F2FF);
    }

    private void drawStepper(GuiGraphics g, int x, int y, int w, String label, String value) {
        g.fill(x, y, x + w, y + 38, PANEL_LIGHT);
        g.drawString(font, label, x + 9, y + 13, TEXT, false);
        g.drawString(font, "−", x + w - 67, y + 12, TEXT, false);
        g.drawString(font, value, x + w - 51, y + 13, 0xFFCFC8FF, false);
        g.drawString(font, "+", x + w - 13, y + 12, TEXT, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (event.button() != 0) return super.mouseClicked(event, doubled);
        double mouseX = event.x();
        double mouseY = event.y();
        int cx = left + 136;
        int colW = (panelWidth - 166) / 2;
        int gap = 12;
        int rowY = top + 58;
        if (hit(mouseX, mouseY, cx, rowY, colW, 49)) ChunkFinderClient.finderEnabled = !ChunkFinderClient.finderEnabled;
        else if (hit(mouseX, mouseY, cx + colW + gap, rowY, colW, 49)) ChunkFinderClient.espEnabled = !ChunkFinderClient.espEnabled;
        else if (hit(mouseX, mouseY, cx, rowY + 58, colW, 49)) ChunkFinderClient.geodes = !ChunkFinderClient.geodes;
        else if (hit(mouseX, mouseY, cx + colW + gap, rowY + 58, colW, 49)) ChunkFinderClient.ores = !ChunkFinderClient.ores;
        else if (hit(mouseX, mouseY, cx, rowY + 116, colW, 49)) ChunkFinderClient.baseSignals = !ChunkFinderClient.baseSignals;
        else if (hit(mouseX, mouseY, cx + colW + gap, rowY + 116, colW, 49)) ChunkFinderClient.utility = !ChunkFinderClient.utility;
        else {
            int sy = rowY + 207;
            if (hit(mouseX, mouseY, cx, sy, colW, 38)) {
                if (mouseX < cx + colW - 57) ChunkFinderClient.scanRadius = Math.max(4, ChunkFinderClient.scanRadius - 2);
                else if (mouseX > cx + colW - 24) ChunkFinderClient.scanRadius = Math.min(24, ChunkFinderClient.scanRadius + 2);
            } else if (hit(mouseX, mouseY, cx + colW + gap, sy, colW, 38)) {
                int x = cx + colW + gap;
                if (mouseX < x + colW - 57) ChunkFinderClient.sensitivity = Math.max(10, ChunkFinderClient.sensitivity - 10);
                else if (mouseX > x + colW - 24) ChunkFinderClient.sensitivity = Math.min(100, ChunkFinderClient.sensitivity + 10);
            }
        }
        return true;
    }

    private static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
