package fr.baptistecrts.rupture.corp;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Points de données et confiance des corporations, partagés par tous les joueurs du monde. */
public class CorpData extends SavedData {
    private int points = 0;
    private final int[] delivered = new int[Corporation.values().length];
    private boolean graced = false;

    public static CorpData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(CorpData::load, CorpData::new, "rupture_corporations");
    }

    public static CorpData load(CompoundTag tag) {
        CorpData d = new CorpData();
        d.points = tag.getInt("Points");
        int[] arr = tag.getIntArray("Delivered");
        for (int i = 0; i < Math.min(arr.length, d.delivered.length); i++) d.delivered[i] = arr[i];
        d.graced = tag.getBoolean("Graced");
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("Points", points);
        tag.putIntArray("Delivered", delivered.clone());
        tag.putBoolean("Graced", graced);
        return tag;
    }

    public int points() { return points; }
    public int delivered(Corporation c) { return delivered[c.ordinal()]; }
    public int level(Corporation c) { return Corporation.levelFor(delivered(c)); }
    public boolean graced() { return graced; }

    /** Ajoute une livraison ; renvoie true si le niveau de confiance augmente. */
    public boolean deliver(Corporation c, int amount) {
        int before = level(c);
        delivered[c.ordinal()] += amount;
        points += amount;
        setDirty();
        return level(c) > before;
    }

    public boolean spend(int amount) {
        if (points < amount) return false;
        points -= amount;
        setDirty();
        return true;
    }

    public void setGraced() {
        graced = true;
        setDirty();
    }
}
