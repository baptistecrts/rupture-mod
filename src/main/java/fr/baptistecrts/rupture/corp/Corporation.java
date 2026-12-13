package fr.baptistecrts.rupture.corp;

import fr.baptistecrts.rupture.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.LinkedHashMap;
import java.util.Map;

public enum Corporation {
    ATLAS("Atlas Métallurgie", ChatFormatting.GOLD, 0xFFE0A030),
    CUPRUM("Cuprum Systèmes", ChatFormatting.AQUA, 0xFF40C8C8),
    HALCYON("Halcyon Biotech", ChatFormatting.GREEN, 0xFF6CCB48),
    ORBIS("Orbis Défense", ChatFormatting.RED, 0xFFD04848);

    /** Points livrés nécessaires pour chaque niveau de confiance (0 à 3). */
    public static final int[] THRESHOLDS = {0, 60, 300, 1200};

    public final String displayName;
    public final ChatFormatting color;
    public final int argb;
    private Map<Item, Integer> demands;

    Corporation(String displayName, ChatFormatting color, int argb) {
        this.displayName = displayName;
        this.color = color;
        this.argb = argb;
    }

    public Map<Item, Integer> demands() {
        if (demands == null) {
            Map<Item, Integer> m = new LinkedHashMap<>();
            switch (this) {
                case ATLAS -> {
                    m.put(Items.IRON_INGOT, 1);
                    m.put(ModItems.PLAQUE_METAL.get(), 3);
                    m.put(Items.IRON_BLOCK, 9);
                    m.put(ModItems.ALLIAGE_HELIONITE.get(), 14);
                }
                case CUPRUM -> {
                    m.put(Items.COPPER_INGOT, 1);
                    m.put(ModItems.FIL_CUIVRE.get(), 1);
                    m.put(ModItems.CIRCUIT.get(), 7);
                    m.put(Items.COPPER_BLOCK, 9);
                }
                case HALCYON -> {
                    m.put(ModItems.CHITINE.get(), 3);
                    m.put(ModItems.CRISTAL_HELIONITE.get(), 3);
                    m.put(Items.GLOW_BERRIES, 1);
                    m.put(Items.COAL, 1);
                }
                case ORBIS -> {
                    m.put(ModItems.LINGOT_HELIONITE.get(), 5);
                    m.put(Items.GUNPOWDER, 2);
                    m.put(ModItems.ALLIAGE_HELIONITE.get(), 16);
                    m.put(Items.GOLD_INGOT, 3);
                }
            }
            demands = m;
        }
        return demands;
    }

    public int pointsFor(ItemStack stack) {
        Integer v = demands().get(stack.getItem());
        return v == null ? 0 : v * stack.getCount();
    }

    public boolean accepts(ItemStack stack) {
        return demands().containsKey(stack.getItem());
    }

    public static int levelFor(int delivered) {
        int lvl = 0;
        for (int i = 0; i < THRESHOLDS.length; i++) if (delivered >= THRESHOLDS[i]) lvl = i;
        return lvl;
    }

    public static int progressPercent(int delivered) {
        int lvl = levelFor(delivered);
        if (lvl >= THRESHOLDS.length - 1) return 100;
        int a = THRESHOLDS[lvl], b = THRESHOLDS[lvl + 1];
        return (int) (100L * (delivered - a) / (b - a));
    }

    public static Corporation byId(int id) {
        Corporation[] v = values();
        return v[Math.floorMod(id, v.length)];
    }
}
