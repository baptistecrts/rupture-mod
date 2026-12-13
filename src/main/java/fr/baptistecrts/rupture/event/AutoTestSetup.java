package fr.baptistecrts.rupture.event;

import fr.baptistecrts.rupture.block.DispatcherBlock;
import fr.baptistecrts.rupture.block.MachineBlock;
import fr.baptistecrts.rupture.registry.ModBlocks;
import fr.baptistecrts.rupture.registry.ModEntities;
import fr.baptistecrts.rupture.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Mise en scène pour les captures d'écran automatiques (uniquement avec -Drupture.autotest=true). */
public final class AutoTestSetup {
    public static BlockPos arena;

    private AutoTestSetup() {}

    private static BlockState facing(Block b, Direction d) {
        BlockState s = b.defaultBlockState();
        return s.hasProperty(MachineBlock.FACING) ? s.setValue(MachineBlock.FACING, d) : s;
    }

    public static void stage(MinecraftServer server, int scene) {
        ServerLevel level = server.overworld();
        if (server.getPlayerList().getPlayers().isEmpty()) return;
        ServerPlayer p = server.getPlayerList().getPlayers().get(0);
        level.setDayTime(6000);
        level.setWeatherParameters(6000, 0, false, false);
        if (scene == 1) {
            BlockPos spawn = level.getSharedSpawnPos();
            int x = spawn.getX() + 45, z = spawn.getZ();
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            arena = new BlockPos(x, y, z);
            for (int dx = -14; dx <= 14; dx++) {
                for (int dz = -6; dz <= 16; dz++) {
                    level.setBlock(arena.offset(dx, -1, dz), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                    for (int dy = 0; dy < 10; dy++) level.setBlock(arena.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 2);
                }
            }
            Block[] rowA = {ModBlocks.BASE_CORE.get(), ModBlocks.EXTRACTOR.get(), ModBlocks.SMELTER.get(), ModBlocks.FABRICATOR.get(),
                    ModBlocks.GENERATOR.get(), ModBlocks.SOLAR_PANEL.get(), ModBlocks.TURRET.get()};
            for (int i = 0; i < rowA.length; i++) {
                BlockPos q = arena.offset(-6 + i * 2, 0, 6);
                if (rowA[i] == ModBlocks.EXTRACTOR.get()) level.setBlock(q.below(), ModBlocks.DEPOSIT_IRON.get().defaultBlockState(), 2);
                level.setBlock(q, facing(rowA[i], Direction.NORTH), 2);
            }
            for (int i = 0; i < 4; i++) {
                BlockPos q = arena.offset(-6 + i * 2, 1, 10);
                level.setBlock(q.below(), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                level.setBlock(q, facing(ModBlocks.DISPATCHER.get(), Direction.NORTH).setValue(DispatcherBlock.CORP, i), 2);
            }
            level.setBlock(arena.offset(2, 0, 10), facing(ModBlocks.TERMINAL.get(), Direction.NORTH), 2);
            level.setBlock(arena.offset(4, 0, 10), facing(ModBlocks.EXTRACTOR_MK2.get(), Direction.NORTH), 2);
            level.setBlock(arena.offset(4, -1, 10), ModBlocks.DEPOSIT_HELIONITE.get().defaultBlockState(), 2);
            for (int i = 0; i < 6; i++) level.setBlock(arena.offset(-6 + i, 0, 3), facing(ModBlocks.CONVEYOR.get(), Direction.EAST), 2);
            Block[] plants = {ModBlocks.HERBE_ROUILLE.get(), ModBlocks.FOUGERE_ALIEN.get(), ModBlocks.CHAMPIGNON_LUMINEUX.get(),
                    ModBlocks.CRISTAL_ALIEN.get(), ModBlocks.BUISSON_HYDRA.get()};
            for (int i = 0; i < plants.length; i++) {
                BlockPos q = arena.offset(1 + i, 0, 3);
                level.setBlock(q.below(), Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                level.setBlock(q, plants[i].defaultBlockState(), 2);
            }
            p.getInventory().setItem(0, new ItemStack(ModItems.PULSE_RIFLE.get()));
            p.getInventory().setItem(1, new ItemStack(ModItems.SCATTER_GUN.get()));
            p.getInventory().setItem(2, new ItemStack(ModItems.MINING_LASER.get()));
            p.getInventory().setItem(3, new ItemStack(ModItems.GRENADE.get(), 8));
            p.getInventory().setItem(4, new ItemStack(ModItems.MEDPACK.get()));
            p.getInventory().setItem(5, new ItemStack(ModItems.BASE_CORE.get()));
            p.getInventory().setItem(6, new ItemStack(ModItems.EXTRACTOR.get()));
            p.getInventory().setItem(7, new ItemStack(ModItems.DISPATCHER.get()));
            p.getInventory().setItem(8, new ItemStack(ModItems.ENERGY_CELL.get(), 32));
            p.getInventory().selected = 0;
            p.teleportTo(level, arena.getX() + 0.5, arena.getY(), arena.getZ() - 3.5, 0F, 18F);
        } else if (scene == 2) {
            BlockPos m = arena.offset(0, 0, 0);
            EntityType<?>[] types = {ModEntities.RAMPANT.get(), ModEntities.CRACHEUR.get(), ModEntities.BROYEUR.get(), ModEntities.GLISSEUR.get()};
            for (int i = 0; i < types.length; i++) {
                var e = types[i].create(level);
                if (e instanceof Mob mob) {
                    mob.setNoAi(true);
                    mob.moveTo(m.getX() - 6 + i * 4 + 0.5, m.getY(), m.getZ() + 1.5, 180F, 0F);
                    mob.setYHeadRot(180F);
                    mob.setYBodyRot(180F);
                    level.addFreshEntity(mob);
                }
            }
            p.teleportTo(level, m.getX() + 0.5, m.getY() + 0.5, m.getZ() - 4.5, 0F, 22F);
        } else if (scene == 3) {
            p.teleportTo(level, arena.getX() + 0.5, arena.getY() + 30, arena.getZ() - 30, 0F, 25F);
        }
    }
}
