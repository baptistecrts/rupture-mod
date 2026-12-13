package fr.baptistecrts.rupture.blockentity;

import fr.baptistecrts.rupture.block.SimpleMachineBlock;
import fr.baptistecrts.rupture.registry.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Générateur à combustion : brûle du combustible et envoie l'énergie au noyau. */
public class GeneratorBlockEntity extends MachineBlockEntity implements SimpleMachineBlock.Interactive {
    public static final int FE_PER_TICK = 40;
    private final ItemStackHandler fuel = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return ForgeHooks.getBurnTime(stack, RecipeType.SMELTING) > 0;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final LazyOptional<ItemStackHandler> handler = LazyOptional.of(() -> fuel);
    private int burn = 0;

    public GeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GENERATOR.get(), pos, state);
    }

    @Override
    public void serverTick() {
        BaseCoreBlockEntity core = core();
        if (core == null) return;
        if (burn <= 0 && core.getEnergy() < core.maxEnergy()) {
            ItemStack f = fuel.getStackInSlot(0);
            int time = ForgeHooks.getBurnTime(f, RecipeType.SMELTING);
            if (time > 0) {
                burn = time;
                if (f.hasCraftingRemainingItem()) fuel.setStackInSlot(0, f.getCraftingRemainingItem());
                else fuel.extractItem(0, 1, false);
            }
        }
        if (burn > 0) {
            burn--;
            core.insertEnergy(FE_PER_TICK);
            if (level instanceof ServerLevel sl && level.getGameTime() % 20 == 0) {
                sl.sendParticles(ParticleTypes.LARGE_SMOKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1.1, worldPosition.getZ() + 0.5, 2, 0.15, 0.1, 0.15, 0.01);
            }
            setChanged();
        }
    }

    @Override
    public InteractionResult onUse(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.isEmpty() && fuel.isItemValid(0, held)) {
            ItemStack rest = fuel.insertItem(0, held.copy(), false);
            if (!player.isCreative()) player.setItemInHand(hand, rest);
            return InteractionResult.CONSUME;
        }
        ItemStack f = fuel.getStackInSlot(0);
        if (!f.isEmpty() && player.isShiftKeyDown()) {
            if (!player.getInventory().add(f.copy())) player.drop(f.copy(), false);
            fuel.setStackInSlot(0, ItemStack.EMPTY);
        }
        String msg;
        ChatFormatting color;
        if (!hasCore()) {
            msg = "Générateur : hors de portée d'un noyau de base";
            color = ChatFormatting.RED;
        } else if (burn > 0) {
            msg = "Générateur en marche (+" + FE_PER_TICK + " FE/t) | combustible : " + f.getCount();
            color = ChatFormatting.GREEN;
        } else {
            msg = "Générateur à l'arrêt : ajoute du charbon ou du bois";
            color = ChatFormatting.GOLD;
        }
        player.displayClientMessage(Component.literal(msg).withStyle(color), true);
        return InteractionResult.CONSUME;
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
        tag.put("Fuel", fuel.serializeNBT());
        tag.putInt("Burn", burn);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        fuel.deserializeNBT(tag.getCompound("Fuel"));
        burn = tag.getInt("Burn");
    }
}
