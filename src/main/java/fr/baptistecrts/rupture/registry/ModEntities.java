package fr.baptistecrts.rupture.registry;

import fr.baptistecrts.rupture.RuptureMod;
import fr.baptistecrts.rupture.entity.GrenadeEntity;
import fr.baptistecrts.rupture.entity.VerminEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, RuptureMod.MODID);

    public static final RegistryObject<EntityType<VerminEntity>> RAMPANT = ENTITIES.register("rampant",
            () -> EntityType.Builder.<VerminEntity>of((t, l) -> new VerminEntity(t, l, 4), MobCategory.MONSTER)
                    .sized(1.1F, 0.7F).clientTrackingRange(8).build("rampant"));
    public static final RegistryObject<EntityType<VerminEntity>> BROYEUR = ENTITIES.register("broyeur",
            () -> EntityType.Builder.<VerminEntity>of((t, l) -> new VerminEntity(t, l, 15, false), MobCategory.MONSTER)
                    .sized(2.2F, 1.4F).clientTrackingRange(8).build("broyeur"));
    public static final RegistryObject<EntityType<fr.baptistecrts.rupture.entity.CracheurEntity>> CRACHEUR = ENTITIES.register("cracheur",
            () -> EntityType.Builder.<fr.baptistecrts.rupture.entity.CracheurEntity>of(fr.baptistecrts.rupture.entity.CracheurEntity::new, MobCategory.MONSTER)
                    .sized(1.0F, 0.9F).clientTrackingRange(8).build("cracheur"));
    public static final RegistryObject<EntityType<fr.baptistecrts.rupture.entity.GlisseurEntity>> GLISSEUR = ENTITIES.register("glisseur",
            () -> EntityType.Builder.<fr.baptistecrts.rupture.entity.GlisseurEntity>of(fr.baptistecrts.rupture.entity.GlisseurEntity::new, MobCategory.CREATURE)
                    .sized(0.9F, 1.7F).clientTrackingRange(10).build("glisseur"));
    public static final RegistryObject<EntityType<fr.baptistecrts.rupture.entity.AcidSpitEntity>> ACID_SPIT = ENTITIES.register("acid_spit",
            () -> EntityType.Builder.<fr.baptistecrts.rupture.entity.AcidSpitEntity>of(fr.baptistecrts.rupture.entity.AcidSpitEntity::new, MobCategory.MISC)
                    .sized(0.3F, 0.3F).clientTrackingRange(4).updateInterval(10).build("acid_spit"));
    public static final RegistryObject<EntityType<GrenadeEntity>> GRENADE = ENTITIES.register("grenade",
            () -> EntityType.Builder.<GrenadeEntity>of(GrenadeEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("grenade"));

    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(RAMPANT.get(), VerminEntity.rampantAttributes().build());
        event.put(BROYEUR.get(), VerminEntity.broyeurAttributes().build());
        event.put(CRACHEUR.get(), fr.baptistecrts.rupture.entity.CracheurEntity.attributes().build());
        event.put(GLISSEUR.get(), fr.baptistecrts.rupture.entity.GlisseurEntity.attributes().build());
    }

    public static void onSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(RAMPANT.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(BROYEUR.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(CRACHEUR.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(GLISSEUR.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                net.minecraft.world.entity.animal.Animal::checkAnimalSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private ModEntities() {}
}
