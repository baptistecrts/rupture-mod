package fr.baptistecrts.rupture.registry;

import fr.baptistecrts.rupture.RuptureMod;
import fr.baptistecrts.rupture.blockentity.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, RuptureMod.MODID);

    public static final RegistryObject<BlockEntityType<BaseCoreBlockEntity>> BASE_CORE = BLOCK_ENTITIES.register("base_core",
            () -> BlockEntityType.Builder.of(BaseCoreBlockEntity::new, ModBlocks.BASE_CORE.get()).build(null));
    public static final RegistryObject<BlockEntityType<ExtractorBlockEntity>> EXTRACTOR = BLOCK_ENTITIES.register("extractor",
            () -> BlockEntityType.Builder.of(ExtractorBlockEntity::new, ModBlocks.EXTRACTOR.get(), ModBlocks.EXTRACTOR_MK2.get()).build(null));
    public static final RegistryObject<BlockEntityType<ConveyorBlockEntity>> CONVEYOR = BLOCK_ENTITIES.register("conveyor",
            () -> BlockEntityType.Builder.of(ConveyorBlockEntity::new, ModBlocks.CONVEYOR.get()).build(null));
    public static final RegistryObject<BlockEntityType<SmelterBlockEntity>> SMELTER = BLOCK_ENTITIES.register("smelter",
            () -> BlockEntityType.Builder.of(SmelterBlockEntity::new, ModBlocks.SMELTER.get()).build(null));
    public static final RegistryObject<BlockEntityType<FabricatorBlockEntity>> FABRICATOR = BLOCK_ENTITIES.register("fabricator",
            () -> BlockEntityType.Builder.of(FabricatorBlockEntity::new, ModBlocks.FABRICATOR.get()).build(null));
    public static final RegistryObject<BlockEntityType<GeneratorBlockEntity>> GENERATOR = BLOCK_ENTITIES.register("generator",
            () -> BlockEntityType.Builder.of(GeneratorBlockEntity::new, ModBlocks.GENERATOR.get()).build(null));
    public static final RegistryObject<BlockEntityType<SolarPanelBlockEntity>> SOLAR_PANEL = BLOCK_ENTITIES.register("solar_panel",
            () -> BlockEntityType.Builder.of(SolarPanelBlockEntity::new, ModBlocks.SOLAR_PANEL.get()).build(null));
    public static final RegistryObject<BlockEntityType<DispatcherBlockEntity>> DISPATCHER = BLOCK_ENTITIES.register("dispatcher",
            () -> BlockEntityType.Builder.of(DispatcherBlockEntity::new, ModBlocks.DISPATCHER.get()).build(null));
    public static final RegistryObject<BlockEntityType<TurretBlockEntity>> TURRET = BLOCK_ENTITIES.register("turret",
            () -> BlockEntityType.Builder.of(TurretBlockEntity::new, ModBlocks.TURRET.get()).build(null));

    private ModBlockEntities() {}
}
