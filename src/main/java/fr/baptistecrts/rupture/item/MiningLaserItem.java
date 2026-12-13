package fr.baptistecrts.rupture.item;

import fr.baptistecrts.rupture.block.DepositBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;

/** Laser de minage : rayon continu qui blesse, mine et récolte les gisements. Il chauffe. */
public class MiningLaserItem extends Item {
    public static final int MAX_HEAT = 200;
    private final int tier;

    public MiningLaserItem(Properties props, int tier) {
        super(props.stacksTo(1));
        this.tier = tier;
    }

    private float damage() { return tier >= 2 ? 4.0F : 2.0F; }
    private double range() { return tier >= 2 ? 32.0 : 22.0; }
    private int heatPerTick() { return tier >= 2 ? 1 : 2; }

    public static int heat(ItemStack s) { return s.getOrCreateTag().getInt("Heat"); }
    public static boolean overheated(ItemStack s) { return s.getOrCreateTag().getBoolean("Overheated"); }

    private static void setHeat(ItemStack s, int h) {
        s.getOrCreateTag().putInt("Heat", Mth.clamp(h, 0, MAX_HEAT));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (overheated(stack)) {
            if (!level.isClientSide) player.displayClientMessage(Component.literal("Laser en surchauffe, attends qu'il refroidisse !").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remaining) {
        if (!(user instanceof Player player)) return;
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0F);
        Vec3 end = start.add(look.scale(range()));
        BlockHitResult blockHit = level.clip(new ClipContext(start, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        Vec3 beamEnd = blockHit.getType() == HitResult.Type.MISS ? end : blockHit.getLocation();
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(level, player, start, beamEnd,
                new AABB(start, beamEnd).inflate(1.0), e -> e.isPickable() && !e.isSpectator() && e != player && e instanceof LivingEntity);
        if (entityHit != null) beamEnd = entityHit.getLocation();

        if (level.isClientSide) {
            Vec3 from = start.add(look.scale(0.6)).add(0, -0.15, 0);
            Vec3 step = beamEnd.subtract(from);
            int n = (int) Math.max(3, step.length() * 2.5);
            DustParticleOptions dust = new DustParticleOptions(tier >= 2 ? new Vector3f(0.3F, 0.8F, 1.0F) : new Vector3f(1.0F, 0.35F, 0.1F), 0.7F);
            for (int i = 0; i < n; i++) {
                Vec3 p = from.add(step.scale((double) i / n));
                level.addParticle(dust, p.x, p.y, p.z, 0, 0, 0);
            }
            return;
        }

        int h = heat(stack) + heatPerTick();
        setHeat(stack, h);
        if (h >= MAX_HEAT) {
            stack.getOrCreateTag().putBoolean("Overheated", true);
            player.releaseUsingItem();
            level.playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.8f, 1.2f);
            return;
        }
        int used = getUseDuration(stack) - remaining;
        if (used % 6 == 0) {
            level.playSound(null, player.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 0.5f, 2.0f);
        }
        if (entityHit != null) {
            Entity target = entityHit.getEntity();
            if (used % 4 == 0) {
                target.hurt(player.damageSources().playerAttack(player), damage());
                target.setSecondsOnFire(1);
            }
            stack.getOrCreateTag().remove("MinePos");
            return;
        }
        if (blockHit.getType() != HitResult.Type.BLOCK) return;
        BlockPos pos = blockHit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof DepositBlock deposit) {
            if (used % (tier >= 2 ? 10 : 16) == 0) {
                Block.popResource(level, pos.above(), deposit.resource(1));
                level.levelEvent(2001, pos, Block.getId(state));
            }
            return;
        }
        float hardness = state.getDestroySpeed(level, pos);
        if (state.isAir() || hardness < 0 || hardness > (tier >= 2 ? 6.0F : 3.5F) || level.getBlockEntity(pos) != null) return;
        long key = pos.asLong();
        int progress = stack.getOrCreateTag().getLong("MinePos") == key ? stack.getOrCreateTag().getInt("MineProgress") + 1 : 0;
        stack.getOrCreateTag().putLong("MinePos", key);
        stack.getOrCreateTag().putInt("MineProgress", progress);
        int needed = (int) Math.max(3, hardness * (tier >= 2 ? 3 : 6));
        if (progress >= needed && player instanceof ServerPlayer sp) {
            sp.gameMode.destroyBlock(pos);
            stack.getOrCreateTag().putInt("MineProgress", 0);
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide) return;
        boolean using = entity instanceof LivingEntity le && le.isUsingItem() && le.getUseItem() == stack;
        if (!using && level.getGameTime() % 2 == 0) {
            int h = heat(stack);
            if (h > 0) setHeat(stack, h - 1);
            if (overheated(stack) && h <= MAX_HEAT / 3) stack.getOrCreateTag().putBoolean("Overheated", false);
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return heat(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * heat(stack) / MAX_HEAT);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return overheated(stack) ? 0xFF2020 : Mth.hsvToRgb(Math.max(0.0F, 0.17F - 0.17F * heat(stack) / MAX_HEAT), 1.0F, 1.0F);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.rupture.mining_laser").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Chaleur : " + heat(stack) * 100 / MAX_HEAT + "%").withStyle(overheated(stack) ? ChatFormatting.RED : ChatFormatting.GOLD));
    }
}
