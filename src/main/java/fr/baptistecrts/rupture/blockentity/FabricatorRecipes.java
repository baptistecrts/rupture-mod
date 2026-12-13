package fr.baptistecrts.rupture.blockentity;

import fr.baptistecrts.rupture.registry.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public final class FabricatorRecipes {
    public record Recipe(Supplier<Item> a, int countA, @Nullable Supplier<Item> b, int countB, Supplier<ItemStack> result, int time) {
        boolean uses(ItemStack s, Supplier<Item> item, int count) {
            return item != null && s.is(item.get()) && s.getCount() >= count;
        }

        /** Renvoie 0 si a est dans le slot 0, 1 si a est dans le slot 1, -1 si la recette ne correspond pas. */
        public int match(ItemStack s0, ItemStack s1) {
            if (b == null) {
                if (uses(s0, a, countA) && s1.isEmpty()) return 0;
                if (uses(s1, a, countA) && s0.isEmpty()) return 1;
                return -1;
            }
            if (uses(s0, a, countA) && uses(s1, b, countB)) return 0;
            if (uses(s1, a, countA) && uses(s0, b, countB)) return 1;
            return -1;
        }
    }

    private static List<Recipe> recipes;

    private FabricatorRecipes() {}

    public static List<Recipe> all() {
        if (recipes == null) {
            List<Recipe> r = new ArrayList<>();
            r.add(new Recipe(() -> Items.IRON_INGOT, 2, null, 0, () -> new ItemStack(ModItems.PLAQUE_METAL.get()), 60));
            r.add(new Recipe(() -> Items.COPPER_INGOT, 1, null, 0, () -> new ItemStack(ModItems.FIL_CUIVRE.get(), 3), 40));
            r.add(new Recipe(() -> ModItems.PLAQUE_METAL.get(), 1, () -> ModItems.FIL_CUIVRE.get(), 2, () -> new ItemStack(ModItems.CIRCUIT.get()), 100));
            r.add(new Recipe(() -> ModItems.LINGOT_HELIONITE.get(), 1, () -> ModItems.PLAQUE_METAL.get(), 2, () -> new ItemStack(ModItems.ALLIAGE_HELIONITE.get()), 160));
            r.add(new Recipe(() -> ModItems.CHITINE.get(), 4, () -> ModItems.PLAQUE_METAL.get(), 1, () -> new ItemStack(ModItems.REPAIR_KIT.get()), 120));
            r.add(new Recipe(() -> Items.GUNPOWDER, 2, () -> ModItems.PLAQUE_METAL.get(), 1, () -> new ItemStack(ModItems.GRENADE.get(), 2), 80));
            r.add(new Recipe(() -> ModItems.CIRCUIT.get(), 2, () -> ModItems.ALLIAGE_HELIONITE.get(), 1, () -> new ItemStack(ModItems.CORE_MODULE.get()), 300));
            r.add(new Recipe(() -> ModItems.CHITINE.get(), 3, () -> Items.GLOW_BERRIES, 4, () -> new ItemStack(ModItems.MEDPACK.get()), 200));
            r.add(new Recipe(() -> ModItems.FIL_CUIVRE.get(), 2, () -> ModItems.CRISTAL_HELIONITE.get(), 1, () -> new ItemStack(ModItems.ENERGY_CELL.get(), 4), 80));
            r.add(new Recipe(() -> ModItems.GLANDE_ACIDE.get(), 2, () -> ModItems.PLAQUE_METAL.get(), 1, () -> new ItemStack(ModItems.GRENADE.get(), 3), 80));
            recipes = r;
        }
        return recipes;
    }
}
