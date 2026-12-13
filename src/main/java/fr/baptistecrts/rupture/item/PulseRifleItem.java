package fr.baptistecrts.rupture.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

/** Fusil à impulsions : tir automatique tant qu'on maintient clic droit. */
public class PulseRifleItem extends GunItem {
    public PulseRifleItem(Properties props) {
        super(props);
    }

    @Override public int magazine() { return 30; }
    @Override public int ammoPerCell() { return 30; }
    @Override public int reloadTicks() { return 40; }
    @Override protected Vector3f tracerColor() { return new Vector3f(0.3F, 0.85F, 1.0F); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() || ammo(stack) <= 0) {
            startReload(level, player, stack);
            return InteractionResultHolder.consume(stack);
        }
        if (reload(stack) > 0) return InteractionResultHolder.fail(stack);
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
        int used = getUseDuration(stack) - remaining;
        if (used % 4 != 0) return;
        if (ammo(stack) <= 0 || reload(stack) > 0) {
            player.releaseUsingItem();
            if (!level.isClientSide) startReload(level, player, stack);
            return;
        }
        if (level.isClientSide) {
            player.setXRot(player.getXRot() - 0.7F);
            return;
        }
        setAmmo(stack, ammo(stack) - 1);
        hitscan(level, player, player.getViewVector(1.0F), 48.0, 4.0F);
        level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 0.5F, 1.9F);
    }
}
