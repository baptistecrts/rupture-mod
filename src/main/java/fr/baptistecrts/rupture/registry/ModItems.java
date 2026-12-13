package fr.baptistecrts.rupture.registry;

import fr.baptistecrts.rupture.RuptureMod;
import fr.baptistecrts.rupture.item.*;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, RuptureMod.MODID);

    private static RegistryObject<Item> block(RegistryObject<Block> b) {
        return ITEMS.register(b.getId().getPath(), () -> new BlockItem(b.get(), new Item.Properties()));
    }

    private static RegistryObject<Item> simple(String name) {
        return ITEMS.register(name, () -> new TooltipItem(new Item.Properties(), name));
    }

    // Blocs
    public static final RegistryObject<Item> BASE_CORE = block(ModBlocks.BASE_CORE);
    public static final RegistryObject<Item> EXTRACTOR = block(ModBlocks.EXTRACTOR);
    public static final RegistryObject<Item> EXTRACTOR_MK2 = block(ModBlocks.EXTRACTOR_MK2);
    public static final RegistryObject<Item> CONVEYOR = block(ModBlocks.CONVEYOR);
    public static final RegistryObject<Item> SMELTER = block(ModBlocks.SMELTER);
    public static final RegistryObject<Item> FABRICATOR = block(ModBlocks.FABRICATOR);
    public static final RegistryObject<Item> GENERATOR = block(ModBlocks.GENERATOR);
    public static final RegistryObject<Item> SOLAR_PANEL = block(ModBlocks.SOLAR_PANEL);
    public static final RegistryObject<Item> DISPATCHER = block(ModBlocks.DISPATCHER);
    public static final RegistryObject<Item> TURRET = block(ModBlocks.TURRET);
    public static final RegistryObject<Item> TERMINAL = block(ModBlocks.TERMINAL);
    public static final RegistryObject<Item> DEPOSIT_IRON = block(ModBlocks.DEPOSIT_IRON);
    public static final RegistryObject<Item> DEPOSIT_COPPER = block(ModBlocks.DEPOSIT_COPPER);
    public static final RegistryObject<Item> DEPOSIT_COAL = block(ModBlocks.DEPOSIT_COAL);
    public static final RegistryObject<Item> DEPOSIT_HELIONITE = block(ModBlocks.DEPOSIT_HELIONITE);
    public static final RegistryObject<Item> BURNING_ROCK = block(ModBlocks.BURNING_ROCK);
    public static final RegistryObject<Item> CHITIN_BLOCK = block(ModBlocks.CHITIN_BLOCK);

    // Ressources et composants
    public static final RegistryObject<Item> CRISTAL_HELIONITE = simple("cristal_helionite");
    public static final RegistryObject<Item> LINGOT_HELIONITE = simple("lingot_helionite");
    public static final RegistryObject<Item> CHITINE = simple("chitine");
    public static final RegistryObject<Item> PLAQUE_METAL = simple("plaque_metal");
    public static final RegistryObject<Item> FIL_CUIVRE = simple("fil_cuivre");
    public static final RegistryObject<Item> CIRCUIT = simple("circuit");
    public static final RegistryObject<Item> ALLIAGE_HELIONITE = simple("alliage_helionite");
    public static final RegistryObject<Item> CORE_MODULE = simple("core_module");
    public static final RegistryObject<Item> REPAIR_KIT = simple("repair_kit");

    // Équipement
    public static final RegistryObject<Item> MINING_LASER = ITEMS.register("mining_laser", () -> new MiningLaserItem(new Item.Properties(), 1));
    public static final RegistryObject<Item> MINING_LASER_MK2 = ITEMS.register("mining_laser_mk2", () -> new MiningLaserItem(new Item.Properties(), 2));
    public static final RegistryObject<Item> GRENADE = ITEMS.register("grenade", () -> new GrenadeItem(new Item.Properties()));
    public static final RegistryObject<Item> MEDPACK = ITEMS.register("medpack", () -> new MedpackItem(new Item.Properties()));
    public static final RegistryObject<Item> ORDRE_DE_GRACE = ITEMS.register("ordre_de_grace", () -> new GraceItem(new Item.Properties()));

    // Œufs
    public static final RegistryObject<Item> RAMPANT_SPAWN_EGG = ITEMS.register("rampant_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.RAMPANT, 0x3B1F4A, 0x9BE03C, new Item.Properties()));
    public static final RegistryObject<Item> BROYEUR_SPAWN_EGG = ITEMS.register("broyeur_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.BROYEUR, 0x2A2633, 0xE06A2C, new Item.Properties()));

    private ModItems() {}
}
