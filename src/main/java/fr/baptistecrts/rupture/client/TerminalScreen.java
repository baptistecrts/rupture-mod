package fr.baptistecrts.rupture.client;

import fr.baptistecrts.rupture.corp.Corporation;
import fr.baptistecrts.rupture.corp.Offers;
import fr.baptistecrts.rupture.menu.TerminalMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class TerminalScreen extends AbstractContainerScreen<TerminalMenu> {
    private int tab = 0;
    private final List<Button> buyButtons = new ArrayList<>();

    public TerminalScreen(TerminalMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 256;
        this.imageHeight = 190;
    }

    @Override
    protected void init() {
        super.init();
        buyButtons.clear();
        Corporation[] corps = Corporation.values();
        int tw = (imageWidth - 16) / corps.length;
        for (int i = 0; i < corps.length; i++) {
            final int idx = i;
            addRenderableWidget(Button.builder(Component.literal(shortName(corps[i])), b -> {
                tab = idx;
                refresh();
            }).bounds(leftPos + 8 + i * tw, topPos + 20, tw - 2, 18).build());
        }
        for (int i = 0; i < 4; i++) {
            final int offer = i;
            Button b = Button.builder(Component.literal("Acheter"), btn -> {
                if (minecraft != null && minecraft.gameMode != null) {
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, tab * 10 + offer);
                }
            }).bounds(leftPos + imageWidth - 66, topPos + 70 + i * 28, 58, 20).build();
            buyButtons.add(addRenderableWidget(b));
        }
        refresh();
    }

    private static String shortName(Corporation c) {
        return c.displayName.split(" ")[0];
    }

    private void refresh() {
        Corporation corp = Corporation.byId(tab);
        List<Offers.Offer> offers = Offers.of(corp);
        for (int i = 0; i < buyButtons.size(); i++) {
            Button b = buyButtons.get(i);
            if (i >= offers.size()) {
                b.visible = false;
                continue;
            }
            Offers.Offer o = offers.get(i);
            b.visible = true;
            b.active = menu.level(corp) >= o.level() && menu.points() >= o.cost();
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        refresh();
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        MachineScreen.panel(g, leftPos, topPos, imageWidth, imageHeight);
        Corporation corp = Corporation.byId(tab);
        g.fill(leftPos + 8, topPos + 42, leftPos + imageWidth - 8, topPos + 44, corp.argb);
        List<Offers.Offer> offers = Offers.of(corp);
        for (int i = 0; i < offers.size(); i++) {
            int y = topPos + 66 + i * 28;
            g.fill(leftPos + 8, y, leftPos + imageWidth - 8, y + 26, 0xFF22262C);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        Corporation corp = Corporation.byId(tab);
        g.drawString(font, "Terminal de corporation", 8, 7, 0xFFE8E8E8, false);
        String pts = "Points : " + menu.points();
        g.drawString(font, pts, imageWidth - 8 - font.width(pts), 7, 0xFFFFD866, false);
        int lvl = menu.level(corp);
        String conf = corp.displayName + "  -  confiance " + lvl + "/3" + (lvl < 3 ? "  (" + menu.progress(corp) + "% vers le niveau suivant)" : "  (max)");
        g.drawString(font, conf, 8, 50, corp.argb, false);
        List<Offers.Offer> offers = Offers.of(corp);
        for (int i = 0; i < offers.size(); i++) {
            Offers.Offer o = offers.get(i);
            ItemStack stack = o.stack().get();
            int y = 66 + i * 28;
            g.renderItem(stack, 12, y + 5);
            g.renderItemDecorations(font, stack, 12, y + 5);
            String name = stack.getHoverName().getString();
            g.drawString(font, name, 34, y + 4, lvl >= o.level() ? 0xFFFFFFFF : 0xFF777777, false);
            String sub = o.cost() + " points" + (lvl < o.level() ? "  -  confiance " + o.level() + " requise" : "");
            g.drawString(font, sub, 34, y + 15, lvl >= o.level() ? 0xFFFFD866 : 0xFFAA5555, false);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
