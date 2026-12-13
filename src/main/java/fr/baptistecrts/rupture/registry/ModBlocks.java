package fr.baptistecrts.rupture.registry;

import fr.baptistecrts.rupture.RuptureMod;
import fr.baptistecrts.rupture.block.*;
import fr.baptistecrts.rupture.blockentity.*;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, RuptureMod.MODID);

    private static BlockBehaviour.Properties machine() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 6.0F).sound(SoundType.METAL).requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties model3d() {
        return machine().noOcclusion();
    }

    private static BlockBehaviour.Properties plant(MapColor color, int light, boolean replaceable) {
        BlockBehaviour.Properties p = BlockBehaviour.Properties.of().mapColor(color).noCollission().instabreak().sound(SoundType.GRASS)
                .offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(net.minecraft.world.level.material.PushReaction.DESTROY).lightLevel(s -> light);
        return replaceable ? p.replaceable() : p;
    }

    private static BlockBehaviour.Properties deposit(MapColor color, int light) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(3.5F, 8.0F).sound(SoundType.DEEPSLATE).requiresCorrectToolForDrops().lightLevel(s -> light);
    }

    public static final RegistryObject<Block> BASE_CORE = BLOCKS.register("base_core",
            () -> new BaseCoreBlock(model3d().strength(5.0F, 1200.0F).lightLevel(s -> 12)));
    public static final RegistryObject<Block> EXTRACTOR = BLOCKS.register("extractor", () -> new ExtractorBlock(model3d(), 1));
    public static final RegistryObject<Block> EXTRACTOR_MK2 = BLOCKS.register("extractor_mk2", () -> new ExtractorBlock(model3d(), 2));
    public static final RegistryObject<Block> CONVEYOR = BLOCKS.register("conveyor",
            () -> new ConveyorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1.5F).sound(SoundType.METAL).noOcclusion()));
    public static final RegistryObject<Block> SMELTER = BLOCKS.register("smelter",
            () -> new ProcessingBlock<>(model3d().lightLevel(s -> 6), ModBlockEntities.SMELTER, SmelterBlockEntity::new));
    public static final RegistryObject<Block> FABRICATOR = BLOCKS.register("fabricator",
            () -> new ProcessingBlock<>(model3d(), ModBlockEntities.FABRICATOR, FabricatorBlockEntity::new));
    public static final RegistryObject<Block> GENERATOR = BLOCKS.register("generator",
            () -> new SimpleMachineBlock<>(model3d(), ModBlockEntities.GENERATOR, GeneratorBlockEntity::new));
    public static final RegistryObject<Block> SOLAR_PANEL = BLOCKS.register("solar_panel",
            () -> new SimpleMachineBlock<>(model3d(), ModBlockEntities.SOLAR_PANEL, SolarPanelBlockEntity::new));
    public static final RegistryObject<Block> DISPATCHER = BLOCKS.register("dispatcher",
            () -> new DispatcherBlock(model3d(), ModBlockEntities.DISPATCHER, DispatcherBlockEntity::new));
    public static final RegistryObject<Block> TURRET = BLOCKS.register("turret",
            () -> new SimpleMachineBlock<>(model3d(), ModBlockEntities.TURRET, TurretBlockEntity::new));
    public static final RegistryObject<Block> TERMINAL = BLOCKS.register("terminal",
            () -> new TerminalBlock(model3d().lightLevel(s -> 7)));

    public static final RegistryObject<Block> DEPOSIT_IRON = BLOCKS.register("deposit_iron",
            () -> new DepositBlock(deposit(MapColor.RAW_IRON, 0), () -> Items.RAW_IRON));
    public static final RegistryObject<Block> DEPOSIT_COPPER = BLOCKS.register("deposit_copper",
            () -> new DepositBlock(deposit(MapColor.COLOR_ORANGE, 0), () -> Items.RAW_COPPER));
    public static final RegistryObject<Block> DEPOSIT_COAL = BLOCKS.register("deposit_coal",
            () -> new DepositBlock(deposit(MapColor.COLOR_BLACK, 0), () -> Items.COAL));
    public static final RegistryObject<Block> DEPOSIT_HELIONITE = BLOCKS.register("deposit_helionite",
            () -> new DepositBlock(deposit(MapColor.COLOR_CYAN, 6), () -> ModItems.CRISTAL_HELIONITE.get()));

    public static final RegistryObject<Block> BURNING_ROCK = BLOCKS.register("burning_rock",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2.5F, 6.0F).sound(SoundType.BASALT)
                    .requiresCorrectToolForDrops().lightLevel(s -> 10)));
    public static final RegistryObject<Block> CHITIN_BLOCK = BLOCKS.register("chitin_block",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_PURPLE).strength(1.2F, 3.0F).sound(SoundType.WART_BLOCK)));

    public static final RegistryObject<Block> HERBE_ROUILLE = BLOCKS.register("herbe_rouille",
            () -> new AlienPlantBlock(plant(MapColor.COLOR_ORANGE, 0, true), false));
    public static final RegistryObject<Block> FOUGERE_ALIEN = BLOCKS.register("fougere_alien",
            () -> new AlienPlantBlock(plant(MapColor.COLOR_PURPLE, 0, true), false));
    public static final RegistryObject<Block> CHAMPIGNON_LUMINEUX = BLOCKS.register("champignon_lumineux",
            () -> new AlienPlantBlock(plant(MapColor.COLOR_CYAN, 11, false), true));
    public static final RegistryObject<Block> CRISTAL_ALIEN = BLOCKS.register("cristal_alien",
            () -> new AlienPlantBlock(plant(MapColor.COLOR_LIGHT_BLUE, 9, false).sound(SoundType.AMETHYST_CLUSTER), true));
    public static final RegistryObject<Block> BUISSON_HYDRA = BLOCKS.register("buisson_hydra",
            () -> new AlienPlantBlock(plant(MapColor.COLOR_LIGHT_GREEN, 3, false), false));

    private ModBlocks() {}
}
