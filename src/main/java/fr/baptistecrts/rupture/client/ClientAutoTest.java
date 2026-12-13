package fr.baptistecrts.rupture.client;

import fr.baptistecrts.rupture.RuptureMod;
import fr.baptistecrts.rupture.event.AutoTestSetup;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Captures d'écran automatiques pour vérifier les modèles (activé uniquement par -Drupture.autotest=true). */
@Mod.EventBusSubscriber(modid = RuptureMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientAutoTest {
    private static final boolean ENABLED = Boolean.getBoolean("rupture.autotest");
    private static int ticks = 0;
    private static int idle = 0;

    private ClientAutoTest() {}

    private static void shot(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), msg -> RuptureMod.LOGGER.info("Capture : {}", name));
    }

    private static void server(Minecraft mc, int scene) {
        MinecraftServer s = mc.getSingleplayerServer();
        if (s != null) s.execute(() -> AutoTestSetup.stage(s, scene));
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        if (!ENABLED || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            idle++;
            if (idle % 100 == 0) RuptureMod.LOGGER.info("AutoTest attente {} écran {}", idle, mc.screen == null ? "aucun" : mc.screen.getClass().getName());
            if (idle == 1200) shot(mc, "attente_ecran");
            if (idle == 1300 && mc.screen != null) {
                // Clique sur le bouton « continuer » d'un éventuel écran d'avertissement
                for (var child : mc.screen.children()) {
                    if (child instanceof net.minecraft.client.gui.components.Button b) {
                        String t = b.getMessage().getString().toLowerCase();
                        RuptureMod.LOGGER.info("AutoTest bouton : {}", t);
                    }
                }
            }
            return;
        }
        ticks++;
        if (ticks % 50 == 0) RuptureMod.LOGGER.info("AutoTest tick {} fps {}", ticks, mc.getFps());
        switch (ticks) {
            case 60 -> shot(mc, "0_premiere_image");
            case 120 -> ClientTutorial.newTicks = 160;
            case 220 -> shot(mc, "1_reveil_vaisseau");
            case 240 -> {
                mc.player.setYRot(-90F);
                mc.player.setXRot(10F);
            }
            case 300 -> shot(mc, "2_interieur_vaisseau");
            case 320 -> server(mc, 1);
            case 460 -> shot(mc, "3_machines_fusil");
            case 480 -> mc.player.getInventory().selected = 1;
            case 520 -> shot(mc, "4_disperseur");
            case 540 -> server(mc, 2);
            case 660 -> shot(mc, "5_creatures");
            case 680 -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            case 700 -> mc.player.getInventory().selected = 0;
            case 760 -> shot(mc, "6_troisieme_personne");
            case 780 -> {
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                server(mc, 3);
            }
            case 960 -> shot(mc, "7_paysage");
            case 980 -> mc.setScreen(new InventoryScreen(mc.player));
            case 1020 -> shot(mc, "8_inventaire");
            case 1060 -> mc.stop();
            default -> {}
        }
    }
}
