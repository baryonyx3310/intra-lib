package com.intra.lib.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import java.util.function.IntSupplier;

/** Small square {@link TechButton} that shows an icon instead of a label; the icon is drawn by a callback. */
public class IconButton extends TechButton {
    /** Draws icon {@code icon} centred on (x, y), about {@code size} pixels wide, in {@code color}. */
    @FunctionalInterface
    public interface Painter {
        void draw(GuiGraphics g, float x, float y, float size, int icon, int color);
    }

    private final IntSupplier icon;
    private final int accent;
    private final Painter painter;

    public IconButton(int x, int y, int w, int h, Component narration, int accent, IntSupplier icon, Painter painter,
                      OnPress onPress) {
        super(x, y, w, h, Component.empty(), accent, onPress);
        this.icon = icon;
        this.accent = accent;
        this.painter = painter;
        setTooltip(Tooltip.create(narration));
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(g, mouseX, mouseY, partialTick);
        boolean hot = isHoveredOrFocused() && active;
        int color = hot ? 0xFFFFFFFF : 0xFF000000 | accent;
        painter.draw(g, getX() + width / 2f + 2, getY() + height / 2f, 9, icon.getAsInt(), color);
    }
}
