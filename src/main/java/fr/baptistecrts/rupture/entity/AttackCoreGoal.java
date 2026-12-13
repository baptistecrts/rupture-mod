package fr.baptistecrts.rupture.entity;

import fr.baptistecrts.rupture.blockentity.BaseCoreBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Les vermines d'un assaut marchent vers le noyau et le frappent. */
public class AttackCoreGoal extends Goal {
    private final VerminEntity mob;
    private int cooldown = 0;

    public AttackCoreGoal(VerminEntity mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return mob.getCorePos() != null && mob.getTarget() == null;
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void tick() {
        BlockPos core = mob.getCorePos();
        if (core == null) return;
        Vec3 c = Vec3.atCenterOf(core);
        double d = mob.distanceToSqr(c);
        if (d > 7.0) {
            if (mob.getNavigation().isDone() || mob.tickCount % 20 == 0) {
                mob.getNavigation().moveTo(c.x, c.y, c.z, 1.15);
            }
        } else {
            mob.getNavigation().stop();
            mob.getLookControl().setLookAt(c.x, c.y, c.z);
            if (--cooldown <= 0) {
                cooldown = 20;
                BlockEntity be = mob.level().getBlockEntity(core);
                if (be instanceof BaseCoreBlockEntity coreBe && coreBe.isActive()) {
                    coreBe.damage(mob.coreDamage());
                    mob.swing(InteractionHand.MAIN_HAND);
                } else {
                    mob.setCorePos(null);
                }
            }
        }
    }
}
