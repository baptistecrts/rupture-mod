package fr.baptistecrts.rupture.blockentity;

import fr.baptistecrts.rupture.menu.SmelterMenu;
import fr.baptistecrts.rupture.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/** Fonderie électrique : utilise toutes les recettes du four, deux fois plus vite. */
public class SmelterBlockEntity extends ProcessingBlockEntity {
    private Item cachedInput = null;
    private ItemStack cachedResult = ItemStack.EMPTY;
    private int cachedTime = 100;

    public SmelterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SMELTER.get(), pos, state, 1);
    }

    @Override
    protected ItemStack findResult() {
        ItemStack in = items.getStackInSlot(0);
        if (in.isEmpty() || level == null) return ItemStack.EMPTY;
        if (in.getItem() != cachedInput) {
            cachedInput = in.getItem();
            Optional<SmeltingRecipe> r = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SimpleContainer(in), level);
            cachedResult = r.map(x -> x.getResultItem(level.registryAccess()).copy()).orElse(ItemStack.EMPTY);
            cachedTime = r.map(x -> Math.max(20, x.getCookingTime() / 2)).orElse(100);
        }
        return cachedResult;
    }

    @Override
    protected int recipeTime() {
        return cachedTime;
    }

    @Override
    protected void consumeInputs() {
        items.extractItem(0, 1, false);
    }

    @Override
    protected int energyPerTick() {
        return 12;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.rupture.smelter");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new SmelterMenu(id, inv, this, data);
    }
}
