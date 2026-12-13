package fr.baptistecrts.rupture.blockentity;

import fr.baptistecrts.rupture.block.MachineBlock;
import fr.baptistecrts.rupture.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Tapis de transport : déplace une pile vers le bloc situé devant lui. */
public class ConveyorBlockEntity extends MachineBlockEntity {
    public static final int TRAVEL = 10;
    private final ItemStackHandler slot = new ItemStackHandler(1) {
        @Override
        public int getSlotLimit(int s) {
            return 16;
        }

        @Override
        public @NotNull ItemStack insertItem(int s, @NotNull ItemStack stack, boolean simulate) {
            if (!getStackInSlot(0).isEmpty()) return stack;
            return super.insertItem(s, stack, simulate);
        }

        @Override
        protected void onContentsChanged(int s) {
            progress = 0;
            setChanged();
            if (level != null && !level.isClientSide) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            }
        }
    };
    private final LazyOptional<IItemHandler> handler = LazyOptional.of(() -> slot);
    public int progress = 0;

    public ConveyorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CONVEYOR.get(), pos, state);
    }

    public ItemStack getItem() {
        return slot.getStackInSlot(0);
    }

    public Direction facing() {
        return getBlockState().getValue(MachineBlock.FACING);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, ConveyorBlockEntity be) {
        ItemStack stack = be.slot.getStackInSlot(0);
        if (stack.isEmpty()) {
            if (!level.isClientSide && level.getGameTime() % 5 == 0) {
                List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).deflate(0.05).expandTowards(0, 0.3, 0));
                for (ItemEntity ie : items) {
                    if (!ie.isAlive()) continue;
                    ItemStack rest = be.slot.insertItem(0, ie.getItem().copy(), false);
                    if (rest.isEmpty()) ie.discard();
                    else ie.setItem(rest);
                    break;
                }
            }
            return;
        }
        if (be.progress < TRAVEL) {
            be.progress++;
            return;
        }
        if (level.isClientSide) return;
        Direction dir = state.getValue(MachineBlock.FACING);
        ItemStack rest = be.pushTo(dir, stack.copy());
        if (rest.getCount() != stack.getCount()) {
            be.slot.setStackInSlot(0, rest);
        }
    }

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) {
            if (side != null && side == facing()) return LazyOptional.empty();
            return handler.cast();
        }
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
        tag.put("Item", slot.serializeNBT());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        slot.deserializeNBT(tag.getCompound("Item"));
        progress = 0;
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
