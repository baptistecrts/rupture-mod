package fr.baptistecrts.rupture.menu;

import fr.baptistecrts.rupture.blockentity.ProcessingBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.items.SlotItemHandler;

public abstract class MachineMenu extends AbstractContainerMenu {
    protected final ProcessingBlockEntity be;
    protected final ContainerData data;
    private final int machineSlots;
    private final ContainerLevelAccess access;
    private final Block block;

    protected MachineMenu(MenuType<?> type, int id, Inventory inv, ProcessingBlockEntity be, ContainerData data, int[][] inputPos, int[] outputPos) {
        super(type, id);
        this.be = be;
        this.data = data;
        this.block = be.getBlockState().getBlock();
        this.access = ContainerLevelAccess.create(be.getLevel(), be.getBlockPos());
        for (int i = 0; i < inputPos.length; i++) {
            addSlot(new SlotItemHandler(be.items, i, inputPos[i][0], inputPos[i][1]));
        }
        addSlot(new SlotItemHandler(be.items, inputPos.length, outputPos[0], outputPos[1]) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
        machineSlots = inputPos.length + 1;
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
            }
        }
        for (int c = 0; c < 9; c++) {
            addSlot(new Slot(inv, c, 8 + c * 18, 142));
        }
        addDataSlots(data);
    }

    public int progress() { return data.get(0); }
    public int maxProgress() { return data.get(1); }
    public int machineState() { return data.get(2); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack ret = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot.hasItem()) {
            ItemStack s = slot.getItem();
            ret = s.copy();
            if (index < machineSlots) {
                if (!moveItemStackTo(s, machineSlots, machineSlots + 36, true)) return ItemStack.EMPTY;
            } else if (!moveItemStackTo(s, 0, machineSlots - 1, false)) {
                return ItemStack.EMPTY;
            }
            if (s.isEmpty()) slot.set(ItemStack.EMPTY);
            else slot.setChanged();
            if (s.getCount() == ret.getCount()) return ItemStack.EMPTY;
            slot.onTake(player, s);
        }
        return ret;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, block);
    }
}
