package fr.baptistecrts.rupture.client;

import fr.baptistecrts.rupture.tutorial.TutorialSteps;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

import java.util.List;

/** Panneau d'objectif à gauche + pop-ups au centre, façon StarRupture. */
public class TutorialHud implements IGuiOverlay {
    private static final int ORANGE = 0xFFE07B24;

    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;
        Font font = mc.font;
        if (ClientTutorial.active() && mc.screen == null) panel(g, font, height);
        if (ClientTutorial.doneTicks > 0 && ClientTutorial.doneStep >= 0 && ClientTutorial.doneStep < TutorialSteps.count()) {
            TutorialSteps.Step s = TutorialSteps.STEPS.get(ClientTutorial.doneStep);
            String reward = s.reward().isEmpty() ? null : "Récompense : " + s.reward();
            popup(g, font, width, height, "✔ OBJECTIF ACCOMPLI", s.title(), reward, ClientTutorial.doneTicks, 70, 0xFF5BD75B);
        } else if (ClientTutorial.newTicks > 0 && ClientTutorial.active()) {
            TutorialSteps.Step s = TutorialSteps.STEPS.get(ClientTutorial.step);
            popup(g, font, width, height, "NOUVEL OBJECTIF  " + (ClientTutorial.step + 1) + "/" + TutorialSteps.count(), s.title(), s.desc(), ClientTutorial.newTicks, 160, ORANGE);
        }
    }

    private void panel(GuiGraphics g, Font font, int height) {
        TutorialSteps.Step s = TutorialSteps.STEPS.get(ClientTutorial.step);
        int w = 168;
        List<FormattedCharSequence> lines = font.split(Component.literal(s.desc()), w - 12);
        int shown = Math.min(lines.size(), 5);
        int h = 30 + shown * 9 + (ClientTutorial.target > 1 ? 12 : 0);
        int x = 4, y = Math.max(140, height / 2 - h / 2);
        g.fill(x, y, x + w, y + h, 0xA0101317);
        g.fill(x, y, x + 2, y + h, ORANGE);
        g.drawString(font, "OBJECTIF " + (ClientTutorial.step + 1) + "/" + TutorialSteps.count(), x + 7, y + 4, ORANGE, false);
        g.drawString(font, s.title(), x + 7, y + 15, 0xFFFFFFFF, true);
        int ly = y + 27;
        for (int i = 0; i < shown; i++) {
            g.drawString(font, lines.get(i), x + 7, ly, 0xFFC8CCD2, false);
            ly += 9;
        }
        if (ClientTutorial.target > 1) {
            int bw = w - 50;
            int filled = (int) ((float) bw * ClientTutorial.progress / ClientTutorial.target);
            g.fill(x + 7, ly + 3, x + 7 + bw, ly + 8, 0xFF2A2E35);
            g.fill(x + 7, ly + 3, x + 7 + filled, ly + 8, ORANGE);
            g.drawString(font, ClientTutorial.progress + "/" + ClientTutorial.target, x + 12 + bw, ly + 1, 0xFFFFFFFF, false);
        }
    }

    private void popup(GuiGraphics g, Font font, int width, int height, String header, String title, String body, int ticks, int total, int color) {
        float age = total - ticks;
        float alpha = Math.min(1F, Math.min(age / 8F, ticks / 12F));
        if (alpha <= 0.02F) return;
        int a = (int) (alpha * 230) << 24;
        int w = Math.min(300, width - 40);
        List<FormattedCharSequence> lines = body == null ? List.of() : font.split(Component.literal(body), w - 24);
        int h = 42 + lines.size() * 10;
        int x = (width - w) / 2, y = (int) (height * 0.16F);
        g.fill(x, y, x + w, y + h, a | 0x101317);
        g.fill(x, y, x + w, y + 2, ((int) (alpha * 255) << 24) | (color & 0xFFFFFF));
        g.fill(x, y + h - 2, x + w, y + h, ((int) (alpha * 255) << 24) | (color & 0xFFFFFF));
        int ta = Math.max(4, (int) (alpha * 255)) << 24;
        g.drawCenteredString(font, header, width / 2, y + 8, ta | (color & 0xFFFFFF));
        g.pose().pushPose();
        g.pose().translate(width / 2F, y + 20, 0);
        g.pose().scale(1.5F, 1.5F, 1F);
        g.drawCenteredString(font, title, 0, 0, ta | 0xFFFFFF);
        g.pose().popPose();
        int ly = y + 36;
        for (FormattedCharSequence l : lines) {
            g.drawCenteredString(font, l, width / 2, ly, ta | 0xD0D4DA);
            ly += 10;
        }
    }
}
