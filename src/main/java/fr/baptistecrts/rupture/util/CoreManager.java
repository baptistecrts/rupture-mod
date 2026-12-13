package fr.baptistecrts.rupture.util;

import fr.baptistecrts.rupture.blockentity.BaseCoreBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Mémorise la position de tous les noyaux de base d'une dimension. */
public class CoreManager extends SavedData {
    private final Set<Long> cores = new HashSet<>();

    public static CoreManager get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(CoreManager::load, CoreManager::new, "rupture_cores");
    }

    public static CoreManager load(CompoundTag tag) {
        CoreManager m = new CoreManager();
        ListTag list = tag.getList("cores", Tag.TAG_LONG);
        for (Tag t : list) m.cores.add(((LongTag) t).getAsLong());
        return m;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (long l : cores) list.add(LongTag.valueOf(l));
        tag.put("cores", list);
        return tag;
    }

    public void add(BlockPos pos) {
        if (cores.add(pos.asLong())) setDirty();
    }

    public void remove(BlockPos pos) {
        if (cores.remove(pos.asLong())) setDirty();
    }

    public List<BlockPos> positions() {
        List<BlockPos> out = new ArrayList<>();
        for (long l : cores) out.add(BlockPos.of(l));
        return out;
    }

    /** Liste des noyaux chargés (et nettoie ceux qui n'existent plus). */
    public List<BaseCoreBlockEntity> loadedCores(ServerLevel level) {
        List<BaseCoreBlockEntity> out = new ArrayList<>();
        List<BlockPos> dead = new ArrayList<>();
        for (BlockPos p : positions()) {
            if (!level.isLoaded(p)) continue;
            BlockEntity be = level.getBlockEntity(p);
            if (be instanceof BaseCoreBlockEntity core) out.add(core);
            else dead.add(p);
        }
        for (BlockPos p : dead) remove(p);
        return out;
    }

    /** Noyau actif le plus proche dont la zone contient cette position. */
    @Nullable
    public BaseCoreBlockEntity findCoreFor(ServerLevel level, BlockPos pos) {
        BaseCoreBlockEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (BaseCoreBlockEntity core : loadedCores(level)) {
            if (!core.isActive() || !core.contains(pos)) continue;
            double d = core.getBlockPos().distSqr(pos);
            if (d < bestDist) {
                bestDist = d;
                best = core;
            }
        }
        return best;
    }

    public static boolean isProtected(ServerLevel level, BlockPos pos) {
        return get(level).findCoreFor(level, pos) != null;
    }
}
