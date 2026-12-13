package fr.baptistecrts.rupture.client;

import com.mojang.blaze3d.platform.InputConstants;
import fr.baptistecrts.rupture.RuptureMod;
import fr.baptistecrts.rupture.menu.FabricatorMenu;
import fr.baptistecrts.rupture.menu.SmelterMenu;
import fr.baptistecrts.rupture.registry.ModBlockEntities;
import fr.baptistecrts.rupture.registry.ModEntities;
import fr.baptistecrts.rupture.registry.ModMenus;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = RuptureMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {
    public static final KeyMapping DASH = new KeyMapping("key.rupture.dash", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, "key.categories.rupture");

    private ClientSetup() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.<SmelterMenu, MachineScreen<SmelterMenu>>register(ModMenus.SMELTER.get(),
                    (m, inv, title) -> new MachineScreen<>(m, inv, title, 80, "Mets du minerai à fondre"));
            MenuScreens.<FabricatorMenu, MachineScreen<FabricatorMenu>>register(ModMenus.FABRICATOR.get(),
                    (m, inv, title) -> new MachineScreen<>(m, inv, title, 86, "Recettes : voir le Manuel"));
            MenuScreens.register(ModMenus.TERMINAL.get(), TerminalScreen::new);
        });
    }

    @SubscribeEvent
    public static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.RAMPANT.get(), ctx -> new VerminRenderer(ctx, "rampant", 0.8F));
        event.registerEntityRenderer(ModEntities.BROYEUR.get(), ctx -> new VerminRenderer(ctx, "broyeur", 1.6F));
        event.registerEntityRenderer(ModEntities.GRENADE.get(), ThrownItemRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CONVEYOR.get(), ConveyorRenderer::new);
    }

    @SubscribeEvent
    public static void onKeys(RegisterKeyMappingsEvent event) {
        event.register(DASH);
    }

    @SubscribeEvent
    public static void onOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("rupture_meter", new RuptureHud());
    }
}
