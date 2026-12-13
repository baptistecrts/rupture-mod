package fr.baptistecrts.rupture.entity;

import fr.baptistecrts.rupture.registry.ModEntities;
import fr.baptistecrts.rupture.registry.ModItems;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.joml.Vector3f;

/** Crachat d'acide du Cracheur. */
public class AcidSpitEntity extends ThrowableItemProjectile {
    private static final DustParticleOptions ACID = new DustParticleOptions(new Vector3f(0.6F, 1.0F, 0.15F), 1.0F);

    public AcidSpitEntity(EntityType<? extends AcidSpitEntity> type, Level level) {
        super(type, level);
    }

    public AcidSpitEntity(Level level, LivingEntity shooter) {
        super(ModEntities.ACID_SPIT.get(), shooter, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.GLANDE_ACIDE.get();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            level().addParticle(ACID, getX(), getY(), getZ(), 0, 0, 0);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (result.getEntity() instanceof LivingEntity le) {
            le.hurt(damageSources().mobProjectile(this, getOwner() instanceof LivingEntity o ? o : null), 4.0F);
            le.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide) discard();
    }
}
