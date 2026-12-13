package fr.baptistecrts.rupture.blockentity;

import fr.baptistecrts.rupture.Config;
import fr.baptistecrts.rupture.registry.ModBlockEntities;
import fr.baptistecrts.rupture.util.CoreManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BaseCoreBlockEntity extends BlockEntity {
    private int coreLevel = 1;
    private int health = -1;
    private int energy = 0;
    private int lastAlert = 0;
    private int ringTicks = 0;

    public BaseCoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BASE_CORE.get(), pos, state);
    }

    public int getCoreLevel() { return coreLevel; }
    public int maxHealth() { return 150 + 150 * coreLevel; }
    public int getHealth() { return health < 0 ? maxHealth() : health; }
    public int radius() { return Config.CORE_BASE_RADIUS.get() + (coreLevel - 1) * 8; }
    public int maxEnergy() { return 40000 * coreLevel; }
    public int getEnergy() { return energy; }
    public boolean isActive() { return getHealth() > 0; }

    public boolean contains(BlockPos p) {
        int dx = p.getX() - worldPosition.getX();
        int dz = p.getZ() - worldPosition.getZ();
        int dy = p.getY() - worldPosition.getY();
        int r = radius();
        return dx * dx + dz * dz <= r * r && dy >= -16 && dy <= 48;
    }

    public int insertEnergy(int amount) {
        if (!isActive()) return 0;
        int accepted = Math.min(amount, maxEnergy() - energy);
        if (accepted > 0) {
            energy += accepted;
            setChanged();
        }
        return accepted;
    }

    public boolean tryConsume(int amount) {
        if (!isActive() || energy < amount) return false;
        energy -= amount;
        setChanged();
        return true;
    }

    public boolean upgrade() {
        if (coreLevel >= 3) return false;
        float ratio = (float) getHealth() / maxHealth();
        coreLevel++;
        health = Math.max(1, Math.round(ratio * maxHealth()));
        setChanged();
        return true;
    }

    public void repair(int amount) {
        health = Math.min(maxHealth(), getHealth() + amount);
        setChanged();
        sync();
    }

    public void damage(int amount) {
        if (!isActive() || level == null) return;
        health = Math.max(0, getHealth() - amount);
        setChanged();
        sync();
        if (level instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.CRIT, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, 6, 0.4, 0.4, 0.4, 0.1);
            int tick = sl.getServer().getTickCount();
            if (health == 0) {
                level.playSound(null, worldPosition, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 2f, 0.6f);
                for (ServerPlayer p : sl.players()) {
                    p.sendSystemMessage(Component.literal("[Base] Le noyau en " + worldPosition.toShortString()
                            + " est HORS SERVICE ! Répare-le avec un kit de réparation.").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
                }
            } else if (tick - lastAlert > 100) {
                lastAlert = tick;
                for (ServerPlayer p : sl.players()) {
                    if (p.distanceToSqr(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ()) < 128 * 128) {
                        p.displayClientMessage(Component.literal("⚠ Le noyau est attaqué ! (" + health + "/" + maxHealth() + ")").withStyle(ChatFormatting.RED), true);
                    }
                }
            }
        }
    }

    public void showRing() {
        ringTicks = 100;
    }

    private void sync() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BaseCoreBlockEntity be) {
        if (!(level instanceof ServerLevel sl)) return;
        if (level.getGameTime() % 100 == 0) CoreManager.get(sl).add(pos);
        if (be.isActive() && level.getGameTime() % 40 == 0) {
            sl.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.3, pos.getZ() + 0.5, 1, 0.1, 0.2, 0.1, 0.01);
        }
        if (be.ringTicks > 0) {
            be.ringTicks--;
            if (be.ringTicks % 10 == 0) {
                int r = be.radius();
                int points = Math.max(48, r * 6);
                for (int i = 0; i < points; i++) {
                    double a = Math.PI * 2 * i / points;
                    double x = pos.getX() + 0.5 + Math.cos(a) * r;
                    double z = pos.getZ() + 0.5 + Math.sin(a) * r;
                    int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
                    sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y + 0.2, z, 1, 0, 0.1, 0, 0);
                }
            }
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel sl) CoreManager.get(sl).add(worldPosition);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("CoreLevel", coreLevel);
        tag.putInt("Health", getHealth());
        tag.putInt("Energy", energy);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        coreLevel = Math.max(1, Math.min(3, tag.getInt("CoreLevel")));
        health = tag.contains("Health") ? tag.getInt("Health") : -1;
        energy = tag.getInt("Energy");
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }
}
