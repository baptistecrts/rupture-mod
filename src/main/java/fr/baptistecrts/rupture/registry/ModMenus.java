package fr.baptistecrts.rupture.registry;

import fr.baptistecrts.rupture.RuptureMod;
import fr.baptistecrts.rupture.menu.FabricatorMenu;
import fr.baptistecrts.rupture.menu.SmelterMenu;
import fr.baptistecrts.rupture.menu.TerminalMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, RuptureMod.MODID);

    public static final RegistryObject<MenuType<SmelterMenu>> SMELTER = MENUS.register("smelter", () -> IForgeMenuType.create(SmelterMenu::new));
    public static final RegistryObject<MenuType<FabricatorMenu>> FABRICATOR = MENUS.register("fabricator", () -> IForgeMenuType.create(FabricatorMenu::new));
    public static final RegistryObject<MenuType<TerminalMenu>> TERMINAL = MENUS.register("terminal", () -> IForgeMenuType.create(TerminalMenu::new));

    private ModMenus() {}
}
