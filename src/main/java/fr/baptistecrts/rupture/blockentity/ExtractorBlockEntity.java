package fr.baptistecrts.rupture.blockentity;

import fr.baptistecrts.rupture.block.DepositBlock;
import fr.baptistecrts.rupture.block.ExtractorBlock;
import fr.baptistecrts.rupture.block.MachineBlock;
import fr.baptistecrts.rupture.registry.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ExtractorBlockEntity extends MachineBlockEntity {
    public static final int ENERGY_PER_OP = 150;
    private final ItemStackHandler buffer = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return false;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final LazyOptional<ItemStackHandler> handler = LazyOptional.of(() -> buffer);
    private int progress = 0;
    private boolean powered = false;

    public ExtractorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.EXTRACTOR.get(), pos, state);
    }

    public int interval() {
        return getBlockState().getBlock() instanceof ExtractorBlock eb && eb.tier >= 2 ? 40 : 100;
    }

    public ItemStack takeAll() {
        ItemStack s = buffer.getStackInSlot(0).copy();
        buffer.setStackInSlot(0, ItemStack.EMPTY);
        return s;
    }

    public Component status() {
        ItemStack s = buffer.getStackInSlot(0);
        if (!hasCore()) {
            return Component.literal("Extracteur : hors de portée d'un noyau de base (pas d'énergie)").withStyle(ChatFormatting.RED);
        }
        if (!powered) {
            return Component.literal("Extracteur : énergie insuffisante, ajoute des générateurs").withStyle(ChatFormatting.GOLD);
        }
        return Component.literal("Extracteur en marche" + (s.isEmpty() ? "" : " (" + s.getCount() + " en stock)")).withStyle(ChatFormatting.GREEN);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ExtractorBlockEntity be) {
        if (!(level.getBlockState(pos.below()).getBlock() instanceof DepositBlock deposit)) return;
        be.progress++;
        if (be.progress >= be.interval()) {
            ItemStack current = be.buffer.getStackInSlot(0);
            ItemStack produced = deposit.resource(1);
            boolean room = current.isEmpty() || (ItemStack.isSameItemSameTags(current, produced) && current.getCount() < current.getMaxStackSize());
            if (room) {
                be.powered = be.consume(ENERGY_PER_OP);
                if (be.powered) {
                    if (current.isEmpty()) be.buffer.setStackInSlot(0, produced);
                    else current.grow(1);
                    be.setChanged();
                    be.progress = 0;
                } else {
                    be.progress = be.interval() - 20;
                }
            } else {
                be.progress = be.interval();
            }
        }
        if (level.getGameTime() % 8 == 0 && !be.buffer.getStackInSlot(0).isEmpty()) {
            Direction front = state.getValue(MachineBlock.FACING);
            Direction[] order = {front, front.getClockWise(), front.getCounterClockWise(), front.getOpposite(), Direction.UP};
            for (Direction d : order) {
                ItemStack stack = be.buffer.getStackInSlot(0);
                if (stack.isEmpty()) break;
                ItemStack rest = be.pushTo(d, stack.copy());
                if (rest.getCount() != stack.getCount()) {
                    be.buffer.setStackInSlot(0, rest);
                    be.setChanged();
                }
            }
        }
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return handler.cast();
        return super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        handler.invalidate();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Buffer", buffer.serializeNBT());
        tag.putInt("Progress", progress);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        buffer.deserializeNBT(tag.getCompound("Buffer"));
        progress = tag.getInt("Progress");
    }
}
