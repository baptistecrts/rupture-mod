package fr.baptistecrts.rupture.blockentity;

import fr.baptistecrts.rupture.menu.FabricatorMenu;
import fr.baptistecrts.rupture.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Fabricateur : assemble des composants à partir de deux ingrédients. */
public class FabricatorBlockEntity extends ProcessingBlockEntity {
    @Nullable
    private FabricatorRecipes.Recipe current;
    private int order = 0;

    public FabricatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FABRICATOR.get(), pos, state, 2);
    }

    @Override
    protected ItemStack findResult() {
        ItemStack s0 = items.getStackInSlot(0), s1 = items.getStackInSlot(1);
        current = null;
        for (FabricatorRecipes.Recipe r : FabricatorRecipes.all()) {
            int m = r.match(s0, s1);
            if (m >= 0) {
                current = r;
                order = m;
                return r.result().get();
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    protected int recipeTime() {
        return current == null ? 100 : current.time();
    }

    @Override
    protected void consumeInputs() {
        if (current == null) return;
        int slotA = order == 0 ? 0 : 1;
        items.extractItem(slotA, current.countA(), false);
        if (current.b() != null) items.extractItem(1 - slotA, current.countB(), false);
    }

    @Override
    protected int energyPerTick() {
        return 20;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.rupture.fabricator");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new FabricatorMenu(id, inv, this, data);
    }
}
