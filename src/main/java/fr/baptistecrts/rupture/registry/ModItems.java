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

    public static final RegistryObject<Item> HERBE_ROUILLE = block(ModBlocks.HERBE_ROUILLE);
    public static final RegistryObject<Item> FOUGERE_ALIEN = block(ModBlocks.FOUGERE_ALIEN);
    public static final RegistryObject<Item> CHAMPIGNON_LUMINEUX = block(ModBlocks.CHAMPIGNON_LUMINEUX);
    public static final RegistryObject<Item> CRISTAL_ALIEN = block(ModBlocks.CRISTAL_ALIEN);
    public static final RegistryObject<Item> BUISSON_HYDRA = block(ModBlocks.BUISSON_HYDRA);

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

    public static final RegistryObject<Item> ENERGY_CELL = simple("energy_cell");
    public static final RegistryObject<Item> GLANDE_ACIDE = simple("glande_acide");

    // Nourriture
    public static final RegistryObject<Item> VIANDE_ALIEN = ITEMS.register("viande_alien", () -> new Item(new Item.Properties()
            .food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(3).saturationMod(0.3F).meat().build())));
    public static final RegistryObject<Item> VIANDE_ALIEN_GRILLEE = ITEMS.register("viande_alien_grillee", () -> new Item(new Item.Properties()
            .food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(8).saturationMod(0.8F).meat().build())));
    public static final RegistryObject<Item> BAIE_HYDRA = ITEMS.register("baie_hydra", () -> new Item(new Item.Properties()
            .food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(2).saturationMod(0.4F).alwaysEat().build())));

    // Équipement
    public static final RegistryObject<Item> MINING_LASER = ITEMS.register("mining_laser", () -> new MiningLaserItem(new Item.Properties(), 1));
    public static final RegistryObject<Item> MINING_LASER_MK2 = ITEMS.register("mining_laser_mk2", () -> new MiningLaserItem(new Item.Properties(), 2));
    public static final RegistryObject<Item> PULSE_RIFLE = ITEMS.register("pulse_rifle", () -> new PulseRifleItem(new Item.Properties()));
    public static final RegistryObject<Item> SCATTER_GUN = ITEMS.register("scatter_gun", () -> new ScatterGunItem(new Item.Properties()));
    public static final RegistryObject<Item> GRENADE = ITEMS.register("grenade", () -> new GrenadeItem(new Item.Properties()));
    public static final RegistryObject<Item> MEDPACK = ITEMS.register("medpack", () -> new MedpackItem(new Item.Properties()));
    public static final RegistryObject<Item> ORDRE_DE_GRACE = ITEMS.register("ordre_de_grace", () -> new GraceItem(new Item.Properties()));

    // Œufs
    public static final RegistryObject<Item> RAMPANT_SPAWN_EGG = ITEMS.register("rampant_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.RAMPANT, 0x3B1F4A, 0x9BE03C, new Item.Properties()));
    public static final RegistryObject<Item> BROYEUR_SPAWN_EGG = ITEMS.register("broyeur_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.BROYEUR, 0x2A2633, 0xE06A2C, new Item.Properties()));

    public static final RegistryObject<Item> CRACHEUR_SPAWN_EGG = ITEMS.register("cracheur_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.CRACHEUR, 0x2F3A24, 0xB8FF3A, new Item.Properties()));
    public static final RegistryObject<Item> GLISSEUR_SPAWN_EGG = ITEMS.register("glisseur_spawn_egg",
            () -> new ForgeSpawnEggItem(ModEntities.GLISSEUR, 0x3A6D7A, 0xC8D8A8, new Item.Properties()));

    private ModItems() {}
}
