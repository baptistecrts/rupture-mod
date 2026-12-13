package fr.baptistecrts.rupture.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Disperseur : fusil à pompe à énergie, 8 plombs en cône. */
public class ScatterGunItem extends GunItem {
    public ScatterGunItem(Properties props) {
        super(props);
    }

    @Override public int magazine() { return 6; }
    @Override public int ammoPerCell() { return 6; }
    @Override public int reloadTicks() { return 50; }
    @Override protected Vector3f tracerColor() { return new Vector3f(1.0F, 0.55F, 0.15F); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() || ammo(stack) <= 0) {
            startReload(level, player, stack);
            return InteractionResultHolder.consume(stack);
        }
        if (reload(stack) > 0) return InteractionResultHolder.fail(stack);
        player.getCooldowns().addCooldown(this, 18);
        if (level.isClientSide) {
            player.setXRot(player.getXRot() - 4.0F);
            Vec3 back = player.getViewVector(1.0F).scale(-0.35);
            player.push(back.x, 0.05, back.z);
            return InteractionResultHolder.success(stack);
        }
        setAmmo(stack, ammo(stack) - 1);
        Vec3 look = player.getViewVector(1.0F);
        for (int i = 0; i < 8; i++) {
            Vec3 dir = look.add(player.getRandom().nextGaussian() * 0.07, player.getRandom().nextGaussian() * 0.07, player.getRandom().nextGaussian() * 0.07).normalize();
            hitscan(level, player, dir, 16.0, 2.5F);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.45F, 1.8F);
        return InteractionResultHolder.consume(stack);
    }
}
