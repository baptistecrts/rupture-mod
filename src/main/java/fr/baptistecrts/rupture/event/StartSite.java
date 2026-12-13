package fr.baptistecrts.rupture.event;

import fr.baptistecrts.rupture.RuptureMod;
import fr.baptistecrts.rupture.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Construit l'épave de départ au point d'apparition et y réveille chaque nouveau condamné. */
@Mod.EventBusSubscriber(modid = RuptureMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class StartSite {
    private static final Vec3i SPAWN_OFFSET = new Vec3i(23, 5, 8);

    private StartSite() {}

    public static class Data extends SavedData {
        boolean built;
        long spawn;

        static Data load(CompoundTag t) {
            Data d = new Data();
            d.built = t.getBoolean("Built");
            d.spawn = t.getLong("Spawn");
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag t) {
            t.putBoolean("Built", built);
            t.putLong("Spawn", spawn);
            return t;
        }
    }

    private static Data data(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(Data::load, Data::new, "rupture_start");
    }

    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.HIGH)
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        ServerLevel level = p.getServer().overworld();
        Data d = data(level);
        if (!d.built) {
            try {
                build(level, d);
            } catch (Exception e) {
                RuptureMod.LOGGER.error("Impossible de construire l'épave de départ", e);
                d.built = true;
                d.spawn = level.getSharedSpawnPos().asLong();
                d.setDirty();
            }
        }
        CompoundTag persisted = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (!persisted.getBoolean("rupture_arrived")) {
            persisted.putBoolean("rupture_arrived", true);
            p.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
            BlockPos s = BlockPos.of(d.spawn);
            p.teleportTo(level, s.getX() + 0.5, s.getY(), s.getZ() + 0.5, 90F, 0F);
        }
    }

    private static int surface(ServerLevel level, int x, int z) {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    private static boolean isLand(ServerLevel level, int x, int z) {
        int h = surface(level, x, z);
        return h > level.getSeaLevel() && level.getFluidState(new BlockPos(x, h - 1, z)).isEmpty()
                && level.getFluidState(new BlockPos(x, h, z)).isEmpty();
    }

    private static void build(ServerLevel level, Data d) {
        BlockPos base = level.getSharedSpawnPos();
        int bx = base.getX(), bz = base.getZ();
        search:
        for (int r = 0; r <= 160; r += 8) {
            for (int dx = -r; dx <= r; dx += 8) {
                for (int dz = -r; dz <= r; dz += 8) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    if (isLand(level, base.getX() + dx, base.getZ() + dz)
                            && isLand(level, base.getX() + dx + 18, base.getZ() + dz)
                            && isLand(level, base.getX() + dx - 18, base.getZ() + dz)) {
                        bx = base.getX() + dx;
                        bz = base.getZ() + dz;
                        break search;
                    }
                }
            }
        }
        StructureTemplate template = level.getStructureManager().getOrCreate(new ResourceLocation(RuptureMod.MODID, "depart"));
        Vec3i size = template.getSize();
        int h = surface(level, bx, bz);
        BlockPos origin = new BlockPos(bx - size.getX() / 2, h - 2, bz - size.getZ() / 2);
        // générer complètement les tronçons avant de poser l'épave (sinon la végétation repousse dedans)
        for (int cx = (origin.getX() - 16) >> 4; cx <= (origin.getX() + size.getX() + 16) >> 4; cx++) {
            for (int cz = (origin.getZ() - 16) >> 4; cz <= (origin.getZ() + size.getZ() + 16) >> 4; cz++) {
                level.getChunk(cx, cz);
            }
        }
        // dégager les arbres au-dessus de l'épave
        for (int x = -2; x < size.getX() + 2; x++) {
            for (int z = -2; z < size.getZ() + 2; z++) {
                for (int y = 0; y < 30; y++) {
                    BlockPos q = origin.offset(x, y, z);
                    BlockState st = level.getBlockState(q);
                    if (st.is(BlockTags.LOGS) || st.is(BlockTags.LEAVES)) level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
        template.placeInWorld(level, origin, origin, new StructurePlaceSettings(), level.random, 2);
        for (int x = 0; x < size.getX(); x++) {
            for (int z = 0; z < size.getZ(); z++) {
                for (int y = 0; y < size.getY() + 2; y++) {
                    BlockPos q = origin.offset(x, y, z);
                    if (level.getBlockState(q).getBlock() instanceof net.minecraft.world.level.block.BushBlock) {
                        level.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
                    }
                }
            }
        }
        BlockPos spawn = origin.offset(SPAWN_OFFSET);
        level.setDefaultSpawnPos(spawn, 90F);

        // gisements de départ autour de l'épave
        RandomSource r = level.random;
        Block[] near = {ModBlocks.DEPOSIT_IRON.get(), ModBlocks.DEPOSIT_COAL.get(), ModBlocks.DEPOSIT_COPPER.get(), ModBlocks.DEPOSIT_IRON.get()};
        int cx = origin.getX() + size.getX() / 2, cz = origin.getZ() + size.getZ() / 2;
        for (int i = 0; i < near.length; i++) {
            double a = Math.PI / 2 * i + 0.4 + r.nextDouble() * 0.6;
            double dist = 26 + r.nextInt(8);
            patch(level, (int) (cx + Math.cos(a) * dist), (int) (cz + Math.sin(a) * dist), near[i], 3);
        }
        double a = r.nextDouble() * Math.PI * 2;
        patch(level, (int) (cx + Math.cos(a) * 70), (int) (cz + Math.sin(a) * 70), ModBlocks.DEPOSIT_HELIONITE.get(), 2);
        d.built = true;
        d.spawn = spawn.asLong();
        d.setDirty();
        RuptureMod.LOGGER.info("Épave de départ construite en {}", spawn);
    }

    private static void patch(ServerLevel level, int x, int z, Block deposit, int radius) {
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius + 1) continue;
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + dx, z + dz) - 1;
                BlockPos q = new BlockPos(x + dx, y, z + dz);
                BlockState st = level.getBlockState(q);
                if (!st.getFluidState().isEmpty() || st.isAir()) continue;
                level.setBlock(q, deposit.defaultBlockState(), 2);
                BlockPos above = q.above();
                if (!level.getBlockState(above).isAir() && level.getBlockState(above).canBeReplaced()) {
                    level.setBlock(above, Blocks.AIR.defaultBlockState(), 2);
                }
            }
        }
    }
}
