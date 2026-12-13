package fr.baptistecrts.rupture.blockentity;

import fr.baptistecrts.rupture.block.DispatcherBlock;
import fr.baptistecrts.rupture.block.SimpleMachineBlock;
import fr.baptistecrts.rupture.corp.CorpData;
import fr.baptistecrts.rupture.corp.Corporation;
import fr.baptistecrts.rupture.registry.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/** Expéditeur orbital : envoie en orbite les marchandises demandées par une corporation. */
public class DispatcherBlockEntity extends MachineBlockEntity implements SimpleMachineBlock.Interactive {
    public static final int LAUNCH_INTERVAL = 200;
    public static final int LAUNCH_ENERGY = 400;
    private final ItemStackHandler cargo = new ItemStackHandler(9) {
        @Override
        public boolean isItemValid(int slot, @NotNull ItemStack stack) {
            return corporation().accepts(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final LazyOptional<ItemStackHandler> handler = LazyOptional.of(() -> cargo);
    private int timer = 0;

    public DispatcherBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DISPATCHER.get(), pos, state);
    }

    public Corporation corporation() {
        return Corporation.byId(getBlockState().getValue(DispatcherBlock.CORP));
    }

    private boolean isEmpty() {
        for (int i = 0; i < cargo.getSlots(); i++) if (!cargo.getStackInSlot(i).isEmpty()) return false;
        return true;
    }

    @Override
    public void serverTick() {
        if (!(level instanceof ServerLevel sl)) return;
        if (isEmpty()) {
            timer = 0;
            return;
        }
        if (++timer < LAUNCH_INTERVAL) return;
        timer = 0;
        if (!consume(LAUNCH_ENERGY)) return;
        Corporation corp = corporation();
        int pts = 0;
        for (int i = 0; i < cargo.getSlots(); i++) {
            pts += corp.pointsFor(cargo.getStackInSlot(i));
            cargo.setStackInSlot(i, ItemStack.EMPTY);
        }
        if (pts <= 0) return;
        CorpData data = CorpData.get(sl.getServer());
        boolean levelUp = data.deliver(corp, pts);
        double x = worldPosition.getX() + 0.5, y = worldPosition.getY() + 1.2, z = worldPosition.getZ() + 0.5;
        for (int i = 0; i < 12; i++) {
            sl.sendParticles(ParticleTypes.FIREWORK, x, y + i * 1.5, z, 4, 0.15, 0.3, 0.15, 0.02);
        }
        sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 6, 0.3, 0.1, 0.3, 0.02);
        level.playSound(null, worldPosition, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.BLOCKS, 2f, 0.6f);
        for (ServerPlayer p : sl.players()) {
            if (p.distanceToSqr(x, y, z) > 64 * 64) continue;
            p.displayClientMessage(Component.literal("» Cargaison envoyée à " + corp.displayName + " : +" + pts + " points (total " + data.points() + ")").withStyle(corp.color), true);
            if (levelUp) {
                p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 60, 20));
                p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("Nouvelles offres au terminal de corporation").withStyle(ChatFormatting.GRAY)));
                p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(corp.displayName + " : confiance niveau " + data.level(corp)).withStyle(corp.color)));
            }
        }
    }

    @Override
    public InteractionResult onUse(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        Corporation corp = corporation();
        if (held.isEmpty() && player.isShiftKeyDown()) {
            if (!isEmpty()) {
                player.displayClientMessage(Component.literal("Vide l'expéditeur avant de changer de corporation.").withStyle(ChatFormatting.RED), true);
                return InteractionResult.CONSUME;
            }
            int next = (getBlockState().getValue(DispatcherBlock.CORP) + 1) % Corporation.values().length;
            level.setBlock(worldPosition, getBlockState().setValue(DispatcherBlock.CORP, next), 3);
            corp = Corporation.byId(next);
            player.displayClientMessage(Component.literal("Expéditeur réglé sur " + corp.displayName).withStyle(corp.color), true);
            return InteractionResult.CONSUME;
        }
        if (!held.isEmpty()) {
            if (corp.accepts(held)) {
                ItemStack rest = held.copy();
                for (int i = 0; i < cargo.getSlots() && !rest.isEmpty(); i++) rest = cargo.insertItem(i, rest, false);
                if (!player.isCreative()) player.setItemInHand(hand, rest);
                player.displayClientMessage(Component.literal("Chargé. Décollage dans " + Math.max(1, (LAUNCH_INTERVAL - timer) / 20) + " s").withStyle(corp.color), true);
            } else {
                player.displayClientMessage(Component.literal(corp.displayName + " ne veut pas de cet objet.").withStyle(ChatFormatting.RED), true);
            }
            return InteractionResult.CONSUME;
        }
        player.sendSystemMessage(Component.literal("=== Expéditeur orbital : " + corp.displayName + " ===").withStyle(corp.color, ChatFormatting.BOLD));
        StringBuilder sb = new StringBuilder("Demandes : ");
        boolean first = true;
        for (Map.Entry<Item, Integer> e : corp.demands().entrySet()) {
            if (!first) sb.append(", ");
            first = false;
            sb.append(new ItemStack(e.getKey()).getHoverName().getString()).append(" (").append(e.getValue()).append(" pt)");
        }
        player.sendSystemMessage(Component.literal(sb.toString()).withStyle(ChatFormatting.GRAY));
        player.sendSystemMessage(Component.literal("Accroupi + clic droit main vide : changer de corporation.").withStyle(ChatFormatting.DARK_GRAY));
        if (!hasCore()) player.sendSystemMessage(Component.literal("Attention : hors de portée d'un noyau, pas d'énergie pour décoller !").withStyle(ChatFormatting.RED));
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
        tag.put("Cargo", cargo.serializeNBT());
        tag.putInt("Timer", timer);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        cargo.deserializeNBT(tag.getCompound("Cargo"));
        timer = tag.getInt("Timer");
    }
}
