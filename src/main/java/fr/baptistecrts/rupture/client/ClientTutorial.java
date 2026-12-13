package fr.baptistecrts.rupture.client;

import fr.baptistecrts.rupture.tutorial.TutorialSteps;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;

/** État du tutoriel côté client. */
public final class ClientTutorial {
    public static int step = -1;
    public static int progress = 0;
    public static int target = 0;
    /** Pop-up « objectif accompli » (titre de l'étape terminée). */
    public static int doneTicks = 0;
    public static int doneStep = -1;
    /** Pop-up « nouvel objectif ». */
    public static int newTicks = 0;

    private ClientTutorial() {}

    public static void receive(int s, int p, int t, int event) {
        Minecraft mc = Minecraft.getInstance();
        if (event == 2) {
            doneStep = s - 1;
            doneTicks = 70;
            newTicks = 0;
            if (mc.player != null) mc.player.playSound(SoundEvents.PLAYER_LEVELUP, 0.6F, 1.2F);
        } else if (event == 1 && s < TutorialSteps.count()) {
            newTicks = 160;
            if (mc.player != null) mc.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.7F, 0.6F);
        }
        step = s;
        progress = p;
        target = t;
    }

    public static void tick() {
        if (doneTicks > 0) {
            doneTicks--;
            if (doneTicks == 0 && step < TutorialSteps.count()) {
                newTicks = 160;
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) mc.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.7F, 0.6F);
            }
        } else if (newTicks > 0) {
            newTicks--;
        }
    }

    public static boolean active() {
        return step >= 0 && step < TutorialSteps.count();
    }
}
