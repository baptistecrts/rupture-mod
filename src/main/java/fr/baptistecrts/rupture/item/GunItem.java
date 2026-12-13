package fr.baptistecrts.rupture.item;

import fr.baptistecrts.rupture.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;

/** Base des armes à énergie : chargeur, rechargement avec des cellules, tir instantané. */
public abstract class GunItem extends Item {
    protected GunItem(Properties props) {
        super(props.stacksTo(1));
    }

    public abstract int magazine();

    public abstract int ammoPerCell();

    public abstract int reloadTicks();

    protected abstract Vector3f tracerColor();

    public static int ammo(ItemStack s) {
        return s.getOrCreateTag().getInt("Ammo");
    }

    public static void setAmmo(ItemStack s, int a) {
        s.getOrCreateTag().putInt("Ammo", a);
    }

    public static int reload(ItemStack s) {
        return s.getOrCreateTag().getInt("Reload");
    }

    /** Lance le rechargement si une cellule d'énergie est disponible. */
    protected boolean startReload(Level level, Player player, ItemStack gun) {
        if (reload(gun) > 0 || ammo(gun) >= magazine()) return false;
        if (!player.getAbilities().instabuild) {
            boolean found = false;
            for (ItemStack s : player.getInventory().items) {
                if (s.is(ModItems.ENERGY_CELL.get())) {
                    s.shrink(1);
                    found = true;
                    break;
                }
            }
            if (!found) {
                if (!level.isClientSide) player.displayClientMessage(Component.literal("Plus de cellules d'énergie !").withStyle(ChatFormatting.RED), true);
                level.playSound(null, player.blockPosition(), SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.6f, 1.4f);
                return false;
            }
        }
        gun.getOrCreateTag().putInt("Reload", reloadTicks());
        level.playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON, SoundSource.PLAYERS, 0.8f, 1.6f);
        return true;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide) return;
        int r = reload(stack);
        if (r > 0) {
            r--;
            stack.getOrCreateTag().putInt("Reload", r);
            if (r == 0) {
                setAmmo(stack, Math.min(magazine(), ammo(stack) + ammoPerCell()));
                level.playSound(null, entity.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 0.5f, 2.0f);
            }
        }
    }

    /** Tir instantané : renvoie le point d'impact. */
    protected Vec3 hitscan(Level level, Player player, Vec3 dir, double range, float damage) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(dir.scale(range));
        BlockHitResult bh = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 stop = bh.getType() == HitResult.Type.MISS ? end : bh.getLocation();
        EntityHitResult eh = ProjectileUtil.getEntityHitResult(level, player, start, stop, new AABB(start, stop).inflate(1.0),
                e -> e.isPickable() && !e.isSpectator() && e != player && e instanceof LivingEntity);
        if (eh != null) {
            stop = eh.getLocation();
            if (!level.isClientSide) {
                Entity t = eh.getEntity();
                t.invulnerableTime = 0;
                t.hurt(player.damageSources().playerAttack(player), damage);
            }
        }
        if (level instanceof ServerLevel sl) {
            Vec3 from = start.add(dir.scale(0.8)).add(0, -0.2, 0);
            Vec3 step = stop.subtract(from);
            int n = (int) Math.max(3, step.length() * 2);
            DustParticleOptions dust = new DustParticleOptions(tracerColor(), 0.6F);
            for (int i = 0; i < n; i++) {
                Vec3 p = from.add(step.scale((double) i / n));
                sl.sendParticles(dust, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            }
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, stop.x, stop.y, stop.z, 4, 0.1, 0.1, 0.1, 0.1);
        }
        return stop;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        if (reload(stack) > 0) return Math.round(13.0F * (1F - (float) reload(stack) / reloadTicks()));
        return Math.round(13.0F * ammo(stack) / magazine());
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return reload(stack) > 0 ? 0xFFAA00 : 0x40D8FF;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Munitions : " + ammo(stack) + "/" + magazine()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("Recharge avec des cellules d'énergie (accroupi + clic droit)").withStyle(ChatFormatting.GRAY));
    }
}
