package fr.baptistecrts.rupture.corp;

import fr.baptistecrts.rupture.registry.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.function.Supplier;

public final class Offers {
    public record Offer(int level, int cost, Supplier<ItemStack> stack) {}

    private Offers() {}

    public static List<Offer> of(Corporation c) {
        return switch (c) {
            case ATLAS -> List.of(
                    new Offer(0, 15, () -> new ItemStack(ModItems.EXTRACTOR.get(), 1)),
                    new Offer(1, 80, () -> new ItemStack(ModItems.CORE_MODULE.get(), 1)),
                    new Offer(2, 120, () -> new ItemStack(ModItems.EXTRACTOR_MK2.get(), 1)),
                    new Offer(3, 250, () -> new ItemStack(ModItems.CORE_MODULE.get(), 1)));
            case CUPRUM -> List.of(
                    new Offer(0, 8, () -> new ItemStack(ModItems.CONVEYOR.get(), 16)),
                    new Offer(1, 40, () -> new ItemStack(ModItems.SOLAR_PANEL.get(), 2)),
                    new Offer(2, 150, () -> new ItemStack(ModItems.TURRET.get(), 1)),
                    new Offer(3, 300, () -> new ItemStack(ModItems.MINING_LASER_MK2.get(), 1)));
            case HALCYON -> List.of(
                    new Offer(0, 25, () -> new ItemStack(ModItems.MEDPACK.get(), 1)),
                    new Offer(1, 40, () -> new ItemStack(ModItems.REPAIR_KIT.get(), 2)),
                    new Offer(2, 60, () -> new ItemStack(Items.GOLDEN_APPLE, 3)),
                    new Offer(3, 300, () -> new ItemStack(Items.TOTEM_OF_UNDYING, 1)));
            case ORBIS -> List.of(
                    new Offer(0, 10, () -> new ItemStack(ModItems.ENERGY_CELL.get(), 16)),
                    new Offer(0, 15, () -> new ItemStack(ModItems.GRENADE.get(), 4)),
                    new Offer(1, 60, () -> new ItemStack(ModItems.PULSE_RIFLE.get(), 1)),
                    new Offer(2, 120, () -> new ItemStack(ModItems.SCATTER_GUN.get(), 1)),
                    new Offer(3, 2000, () -> new ItemStack(ModItems.ORDRE_DE_GRACE.get(), 1)));
        };
    }
}
