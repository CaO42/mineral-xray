package com.mineralxray.mineralxray.client.whitelist;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Left-side whitelist panel drawn beside inventory GUIs (next to JEI).
 * Row layout: [toggle] [icon] [label........] [X]
 */
public final class WhitelistPanel {
    public static final int PANEL_WIDTH = 148;
    public static final int ROW_HEIGHT = 18;
    public static final int PADDING = 3;
    public static final int TITLE_HEIGHT = 14;
    public static final int TOGGLE_SIZE = 10;
    public static final int ICON_SIZE = 16;
    public static final int REMOVE_SIZE = 10;

    private static int scrollOffset = 0;

    private WhitelistPanel() {}

    public static boolean shouldShow(Screen screen) {
        return screen instanceof AbstractContainerScreen<?>;
    }

    public static Rect2i absoluteBounds(Screen screen) {
        int height = panelHeight(screen);
        int x = 4;
        int y = Math.max(4, (screen.height - height) / 2);
        return new Rect2i(x, y, PANEL_WIDTH, height);
    }

    private static int panelHeight(Screen screen) {
        return Mth.clamp(screen.height - 40, 120, 240);
    }

    private static int visibleRows(Rect2i bounds) {
        int listH = bounds.getHeight() - TITLE_HEIGHT - PADDING * 2;
        return Math.max(1, listH / ROW_HEIGHT);
    }

    private static int toggleX(Rect2i bounds) {
        return bounds.getX() + PADDING;
    }

    private static int iconX(Rect2i bounds) {
        return toggleX(bounds) + TOGGLE_SIZE + 2;
    }

    private static int textX(Rect2i bounds) {
        return iconX(bounds) + ICON_SIZE + 2;
    }

    private static int removeX(Rect2i bounds) {
        return bounds.getX() + bounds.getWidth() - PADDING - REMOVE_SIZE;
    }

    public static void render(GuiGraphics graphics, Screen screen, int mouseX, int mouseY) {
        if (!shouldShow(screen)) {
            return;
        }
        Rect2i bounds = absoluteBounds(screen);
        List<WhitelistEntry> entries = WhitelistEditor.entries();
        int maxScroll = Math.max(0, entries.size() - visibleRows(bounds));
        scrollOffset = Mth.clamp(scrollOffset, 0, maxScroll);

        graphics.fill(bounds.getX(), bounds.getY(), bounds.getX() + bounds.getWidth(), bounds.getY() + bounds.getHeight(), 0xC0101010);
        graphics.fill(bounds.getX(), bounds.getY(), bounds.getX() + bounds.getWidth(), bounds.getY() + 1, 0xFF8AF0A0);
        graphics.fill(bounds.getX(), bounds.getY() + bounds.getHeight() - 1, bounds.getX() + bounds.getWidth(), bounds.getY() + bounds.getHeight(), 0xFF8AF0A0);
        graphics.fill(bounds.getX(), bounds.getY(), bounds.getX() + 1, bounds.getY() + bounds.getHeight(), 0xFF8AF0A0);
        graphics.fill(bounds.getX() + bounds.getWidth() - 1, bounds.getY(), bounds.getX() + bounds.getWidth(), bounds.getY() + bounds.getHeight(), 0xFF8AF0A0);

        Font font = Minecraft.getInstance().font;
        graphics.drawString(font, Component.translatable("gui.mineralxray.whitelist.title"),
                bounds.getX() + PADDING, bounds.getY() + 3, 0xFF8AF0A0, false);

        int listTop = bounds.getY() + TITLE_HEIGHT;
        int rows = visibleRows(bounds);
        for (int i = 0; i < rows; i++) {
            int index = i + scrollOffset;
            if (index >= entries.size()) {
                break;
            }
            WhitelistEntry entry = entries.get(index);
            int rowY = listTop + i * ROW_HEIGHT;
            boolean rowHovered = mouseX >= bounds.getX() && mouseX < bounds.getX() + bounds.getWidth()
                    && mouseY >= rowY && mouseY < rowY + ROW_HEIGHT;
            if (rowHovered) {
                graphics.fill(bounds.getX() + 1, rowY, bounds.getX() + bounds.getWidth() - 1, rowY + ROW_HEIGHT, 0x44FFFFFF);
            }

            // Toggle checkbox
            int tx = toggleX(bounds);
            int ty = rowY + (ROW_HEIGHT - TOGGLE_SIZE) / 2;
            graphics.fill(tx, ty, tx + TOGGLE_SIZE, ty + TOGGLE_SIZE, 0xFF303030);
            graphics.fill(tx + 1, ty + 1, tx + TOGGLE_SIZE - 1, ty + TOGGLE_SIZE - 1, entry.enabled() ? 0xFF3DDC84 : 0xFF555555);
            if (entry.enabled()) {
                graphics.drawString(font, "✓", tx + 1, ty + 1, 0xFFFFFFFF, false);
            }

            // Icon
            ItemStack icon = WhitelistIcons.iconFor(entry.id());
            int ix = iconX(bounds);
            int iy = rowY + (ROW_HEIGHT - ICON_SIZE) / 2;
            if (!icon.isEmpty()) {
                graphics.renderItem(icon, ix, iy);
            }

            // Label
            int labelMax = removeX(bounds) - textX(bounds) - 2;
            String clipped = font.plainSubstrByWidth(entry.id(), Math.max(8, labelMax));
            int color = entry.enabled() ? 0xFFE0E0E0 : 0xFF888888;
            graphics.drawString(font, clipped, textX(bounds), rowY + (ROW_HEIGHT - 8) / 2, color, false);

            // Remove button
            int rx = removeX(bounds);
            int ry = rowY + (ROW_HEIGHT - REMOVE_SIZE) / 2;
            boolean removeHovered = mouseX >= rx && mouseX < rx + REMOVE_SIZE && mouseY >= ry && mouseY < ry + REMOVE_SIZE;
            graphics.fill(rx, ry, rx + REMOVE_SIZE, ry + REMOVE_SIZE, removeHovered ? 0xFFAA3333 : 0xFF662222);
            graphics.drawString(font, "×", rx + 2, ry + 1, 0xFFFFFFFF, false);
        }

        if (entries.isEmpty()) {
            graphics.drawWordWrap(font, Component.translatable("gui.mineralxray.whitelist.empty"),
                    bounds.getX() + PADDING, listTop + 4, bounds.getWidth() - PADDING * 2, 0xFFAAAAAA);
        }
    }

    /** @return true if the click was handled. */
    public static boolean mouseClicked(Screen screen, double mouseX, double mouseY, int button) {
        if (!shouldShow(screen) || button != 0) {
            return false;
        }
        Rect2i bounds = absoluteBounds(screen);
        if (!bounds.contains((int) mouseX, (int) mouseY)) {
            return false;
        }
        int listTop = bounds.getY() + TITLE_HEIGHT;
        if (mouseY < listTop) {
            return true;
        }
        int row = (int) ((mouseY - listTop) / ROW_HEIGHT);
        int index = row + scrollOffset;
        List<WhitelistEntry> entries = WhitelistEditor.entries();
        if (index < 0 || index >= entries.size() || row >= visibleRows(bounds)) {
            return true;
        }
        int rowY = listTop + row * ROW_HEIGHT;

        int tx = toggleX(bounds);
        int ty = rowY + (ROW_HEIGHT - TOGGLE_SIZE) / 2;
        if (mouseX >= tx && mouseX < tx + TOGGLE_SIZE && mouseY >= ty && mouseY < ty + TOGGLE_SIZE) {
            WhitelistEditor.toggleEnabledAt(index);
            return true;
        }

        int rx = removeX(bounds);
        int ry = rowY + (ROW_HEIGHT - REMOVE_SIZE) / 2;
        if (mouseX >= rx && mouseX < rx + REMOVE_SIZE && mouseY >= ry && mouseY < ry + REMOVE_SIZE) {
            WhitelistEditor.removeAt(index);
            return true;
        }

        // Ignore clicks on icon/label (avoids confusing toggle vs remove).
        return true;
    }

    public static boolean mouseScrolled(Screen screen, double mouseX, double mouseY, double deltaY) {
        if (!shouldShow(screen)) {
            return false;
        }
        Rect2i bounds = absoluteBounds(screen);
        if (!bounds.contains((int) mouseX, (int) mouseY)) {
            return false;
        }
        List<WhitelistEntry> entries = WhitelistEditor.entries();
        int maxScroll = Math.max(0, entries.size() - visibleRows(bounds));
        if (maxScroll == 0) {
            return true;
        }
        if (deltaY > 0) {
            scrollOffset = Math.max(0, scrollOffset - 1);
        } else if (deltaY < 0) {
            scrollOffset = Math.min(maxScroll, scrollOffset + 1);
        }
        return true;
    }
}
