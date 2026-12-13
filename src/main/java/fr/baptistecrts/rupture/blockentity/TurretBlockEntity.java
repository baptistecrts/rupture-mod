package fr.baptistecrts.rupture.blockentity;

import fr.baptistecrts.rupture.block.SimpleMachineBlock;
import fr.baptistecrts.rupture.registry.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Tourelle de défense : tire sur les créatures hostiles, alimentée par le noyau. */
public class TurretBlockEntity extends MachineBlockEntity implements SimpleMachineBlock.Interactive {
    public static final double RANGE = 16.0;
    public static final int SHOT_ENERGY = 60;
    private int cooldown = 0;

    public TurretBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TURRET.get(), pos, state);
    }

    @Override
    public void serverTick() {
        if (!(level instanceof ServerLevel sl)) return;
        if (cooldown-- > 0) return;
        cooldown = 10;
        Vec3 eye = Vec3.atCenterOf(worldPosition).add(0, 0.7, 0);
        List<LivingEntity> targets = sl.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(RANGE),
                e -> e instanceof Enemy && e.isAlive() && !e.isInvisible());
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity e : targets) {
            Vec3 aim = e.getEyePosition();
            double d = aim.distanceToSqr(eye);
            if (d > RANGE * RANGE || d >= bestD) continue;
            HitResult hit = sl.clip(new ClipContext(eye, aim, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e));
            if (hit.getType() == HitResult.Type.BLOCK && !hit.getLocation().closerThan(aim, 0.6)) continue;
            best = e;
            bestD = d;
        }
        if (best == null) return;
        if (!consume(SHOT_ENERGY)) {
            cooldown = 40;
            return;
        }
        best.hurt(sl.damageSources().magic(), 5.0F);
        Vec3 aim = best.getEyePosition().subtract(0, 0.3, 0);
        Vec3 step = aim.subtract(eye);
        int n = (int) Math.max(4, step.length() * 2);
        for (int i = 0; i <= n; i++) {
            Vec3 p = eye.add(step.scale((double) i / n));
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 1, 0, 0, 0, 0);
        }
        level.playSound(null, worldPosition, SoundEvents.BLAZE_SHOOT, SoundSource.BLOCKS, 0.5f, 1.8f);
    }

    @Override
    public InteractionResult onUse(Player player, InteractionHand hand) {
        String msg = hasCore() ? "Tourelle en ligne (portée " + (int) RANGE + " blocs)" : "Tourelle hors ligne : place-la dans la zone d'un noyau";
        player.displayClientMessage(Component.literal(msg).withStyle(hasCore() ? ChatFormatting.GREEN : ChatFormatting.RED), true);
        return InteractionResult.CONSUME;
    }
}
