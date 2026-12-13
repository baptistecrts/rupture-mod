package fr.baptistecrts.rupture.blockentity;

import fr.baptistecrts.rupture.block.MachineBlock;
import fr.baptistecrts.rupture.util.MachineIO;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Machine de transformation : N entrées, 1 sortie (dernier emplacement), consomme l'énergie du noyau. */
public abstract class ProcessingBlockEntity extends MachineBlockEntity implements MenuProvider {
    protected final int inputs;
    public final ItemStackHandler items;
    private final LazyOptional<IItemHandler> full;
    private final LazyOptional<IItemHandler> io;
    protected int progress = 0;
    protected int maxProgress = 0;
    protected int state = 0; // 0 = inactif, 1 = en marche, 2 = pas d'énergie, 3 = hors base

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int i) {
            return switch (i) {
                case 0 -> progress;
                case 1 -> maxProgress;
                case 2 -> state;
                default -> 0;
            };
        }

        @Override
        public void set(int i, int v) {
            switch (i) {
                case 0 -> progress = v;
                case 1 -> maxProgress = v;
                case 2 -> state = v;
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return 3;
        }
    };

    protected ProcessingBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState bs, int inputs) {
        super(type, pos, bs);
        this.inputs = inputs;
        this.items = new ItemStackHandler(inputs + 1) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
            }

            @Override
            public boolean isItemValid(int slot, @NotNull ItemStack stack) {
                return slot < ProcessingBlockEntity.this.inputs;
            }
        };
        this.full = LazyOptional.of(() -> items);
        this.io = LazyOptional.of(() -> new MachineIO(items, inputs));
    }

    public int outputSlot() {
        return inputs;
    }

    /** Résultat de la recette pour les entrées actuelles (vide si aucune). */
    protected abstract ItemStack findResult();

    /** Durée de la recette en ticks. */
    protected abstract int recipeTime();

    /** Consomme les ingrédients de la recette actuelle. */
    protected abstract void consumeInputs();

    protected abstract int energyPerTick();

    public static void serverTick(Level level, BlockPos pos, BlockState bs, ProcessingBlockEntity be) {
        ItemStack result = be.findResult();
        ItemStack out = be.items.getStackInSlot(be.outputSlot());
        boolean canOutput = !result.isEmpty() && (out.isEmpty()
                || (ItemStack.isSameItemSameTags(out, result) && out.getCount() + result.getCount() <= out.getMaxStackSize()));
        if (canOutput) {
            be.maxProgress = be.recipeTime();
            if (!be.hasCore()) {
                be.state = 3;
            } else if (be.consume(be.energyPerTick())) {
                be.state = 1;
                be.progress++;
                if (be.progress >= be.maxProgress) {
                    be.consumeInputs();
                    if (out.isEmpty()) be.items.setStackInSlot(be.outputSlot(), result.copy());
                    else out.grow(result.getCount());
                    be.progress = 0;
                    be.setChanged();
                }
            } else {
                be.state = 2;
            }
        } else {
            be.progress = 0;
            be.state = 0;
        }
        if (level.getGameTime() % 10 == 0) {
            ItemStack o = be.items.getStackInSlot(be.outputSlot());
            if (!o.isEmpty()) {
                Direction front = bs.getValue(MachineBlock.FACING);
                ItemStack rest = be.pushTo(front, o.copy());
                if (rest.getCount() != o.getCount()) be.items.setStackInSlot(be.outputSlot(), rest);
            }
        }
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return side == null ? full.cast() : io.cast();
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        full.invalidate();
        io.invalidate();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Items", items.serializeNBT());
        tag.putInt("Progress", progress);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.deserializeNBT(tag.getCompound("Items"));
        progress = tag.getInt("Progress");
    }
}
