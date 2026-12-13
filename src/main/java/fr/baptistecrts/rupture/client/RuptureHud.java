package fr.baptistecrts.rupture.client;

import fr.baptistecrts.rupture.util.RuptureClock;
import fr.baptistecrts.rupture.util.RuptureClock.Phase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/** Jauge de Rupture en haut à droite de l'écran. */
public class RuptureHud implements IGuiOverlay {
    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.options.hideGui) return;
        if (mc.level.dimension() != Level.OVERWORLD) return;
        long t = mc.level.getDayTime();
        Phase phase = RuptureClock.phase(t);
        Font font = mc.font;
        int w = 110, x = width - w - 6, y = 6;
        String label;
        int fillColor;
        float frac;
        if (phase == Phase.WAVE) {
            label = "RUPTURE EN COURS " + RuptureClock.format(RuptureClock.ticksLeftInWave(t));
            boolean blink = (t / 10) % 2 == 0;
            fillColor = blink ? 0xFFFF3B1F : 0xFFFFB020;
            frac = RuptureClock.ticksLeftInWave(t) / (float) RuptureClock.wave();
        } else {
            long until = RuptureClock.ticksUntilWave(t);
            frac = RuptureClock.progress(t);
            if (phase == Phase.WARNING) {
                label = "RUPTURE IMMINENTE " + RuptureClock.format(until);
                fillColor = (t / 10) % 2 == 0 ? 0xFFFF3030 : 0xFFAA1010;
            } else {
                label = "Rupture dans " + RuptureClock.format(until);
                fillColor = frac > 0.8F ? 0xFFFF7A1A : 0xFFE0A030;
            }
        }
        g.fill(x - 1, y - 1, x + w + 1, y + 7, 0xC0000000);
        g.fill(x, y, x + Math.round(w * Math.max(0F, Math.min(1F, frac))), y + 6, fillColor);
        int tw = font.width(label);
        g.drawString(font, label, x + w - tw, y + 9, phase == Phase.CALM ? 0xFFE8D8B0 : 0xFFFF6040, true);
    }
}
