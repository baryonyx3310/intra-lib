package com.intra.lib.gui;

import net.minecraft.client.gui.GuiGraphics;

/** Draws small pixel-art bitmaps given as string rows ('#' = lit pixel, anything else = empty). */
public final class BitmapIcon {
    private BitmapIcon() {}

    /**
     * Draws the bitmap centred on (x, y), about {@code size} GUI pixels wide, snapped to the pixel-art grid
     * ({@link GuiDraw#unit()}). {@code glow} (may be 0) is drawn first as a soft one-cell halo around every lit pixel.
     */
    public static void draw(GuiGraphics g, float x, float y, float size, String[] rows, int solid, int glow) {
        int n = rows.length;
        float cell = Math.max(GuiDraw.unit(), Math.round(size / n));
        float x0 = Math.round(x - cell * n * 0.5f), y0 = Math.round(y - cell * n * 0.5f);
        if ((glow >>> 24) != 0) {
            for (int j = 0; j < n; j++) {
                for (int i = 0; i < rows[j].length(); i++) {
                    if (rows[j].charAt(i) != '#') continue;
                    float px = x0 + i * cell, py = y0 + j * cell;
                    GuiDraw.rect(g, px - cell * 0.5f, py - cell * 0.5f, px + cell * 1.5f, py + cell * 1.5f, glow, glow);
                }
            }
        }
        for (int j = 0; j < n; j++) {
            for (int i = 0; i < rows[j].length(); i++) {
                if (rows[j].charAt(i) != '#') continue;
                float px = x0 + i * cell, py = y0 + j * cell;
                GuiDraw.rect(g, px, py, px + cell, py + cell, solid, solid);
            }
        }
    }
}
