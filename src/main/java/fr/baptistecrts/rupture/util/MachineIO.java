package fr.baptistecrts.rupture.util;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

/** Vue « automatisation » d'un inventaire : on n'insère que dans les entrées, on n'extrait que des sorties. */
public class MachineIO implements IItemHandler {
    private final ItemStackHandler inner;
    private final int inputCount;

    public MachineIO(ItemStackHandler inner, int inputCount) {
        this.inner = inner;
        this.inputCount = inputCount;
    }

    @Override
    public int getSlots() { return inner.getSlots(); }

    @Override
    public @NotNull ItemStack getStackInSlot(int slot) { return inner.getStackInSlot(slot); }

    @Override
    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        if (slot >= inputCount) return stack;
        return inner.insertItem(slot, stack, simulate);
    }

    @Override
    public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (slot < inputCount) return ItemStack.EMPTY;
        return inner.extractItem(slot, amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) { return inner.getSlotLimit(slot); }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return slot < inputCount && inner.isItemValid(slot, stack);
    }
}
