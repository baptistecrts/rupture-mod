package fr.baptistecrts.rupture.client;

import fr.baptistecrts.rupture.menu.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/** Interface de machine dessinée sans texture (rectangles). */
public class MachineScreen<M extends MachineMenu> extends AbstractContainerScreen<M> {
    private final int arrowX;
    private final String hint;

    public MachineScreen(M menu, Inventory inv, Component title, int arrowX, String hint) {
        super(menu, inv, title);
        this.arrowX = arrowX;
        this.hint = hint;
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xFF1A1D22);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF3A3F47);
        g.fill(x + 3, y + 3, x + w - 3, y + h - 3, 0xFF2B2F36);
        g.fill(x, y, x + w, y + 2, 0xFFE07B24);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        panel(g, x, y, imageWidth, imageHeight);
        for (Slot s : menu.slots) {
            g.fill(x + s.x - 1, y + s.y - 1, x + s.x + 17, y + s.y + 17, 0xFF15171B);
            g.fill(x + s.x, y + s.y, x + s.x + 16, y + s.y + 16, 0xFF555B65);
        }
        int ax = x + arrowX, ay = y + 38;
        g.fill(ax, ay, ax + 26, ay + 10, 0xFF15171B);
        int max = menu.maxProgress();
        if (max > 0 && menu.progress() > 0) {
            int w = Math.min(24, menu.progress() * 24 / max);
            g.fill(ax + 1, ay + 1, ax + 1 + w, ay + 9, 0xFFE07B24);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, 8, 7, 0xFFE8E8E8, false);
        g.drawString(font, playerInventoryTitle, 8, imageHeight - 94, 0xFFB0B0B0, false);
        String st;
        int color;
        switch (menu.machineState()) {
            case 1 -> { st = "En marche"; color = 0xFF66DD66; }
            case 2 -> { st = "Énergie insuffisante"; color = 0xFFFFAA33; }
            case 3 -> { st = "Hors de la zone d'un noyau"; color = 0xFFFF5555; }
            default -> { st = hint; color = 0xFF9AA0A8; }
        }
        g.drawString(font, st, 8, 60, color, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
