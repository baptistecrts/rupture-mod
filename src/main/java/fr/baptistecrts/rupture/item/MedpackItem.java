package fr.baptistecrts.rupture.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** Medpack : soigne d'un coup, puis se recharge en tuant des ennemis. */
public class MedpackItem extends Item {
    public static final int MAX = 100;

    public MedpackItem(Properties props) {
        super(props.stacksTo(1));
    }

    public static int charge(ItemStack s) {
        return s.hasTag() && s.getTag().contains("Charge") ? s.getTag().getInt("Charge") : MAX;
    }

    public static void addCharge(ItemStack s, int amount) {
        s.getOrCreateTag().putInt("Charge", Math.min(MAX, charge(s) + amount));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (charge(stack) < MAX) {
            if (!level.isClientSide) player.displayClientMessage(Component.literal("Medpack en recharge : " + charge(stack) + "% (tue des ennemis pour le recharger)").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            player.heal(12.0F);
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
            player.removeEffect(MobEffects.POISON);
            stack.getOrCreateTag().putInt("Charge", 0);
            level.playSound(null, player.blockPosition(), SoundEvents.BREWING_STAND_BREW, SoundSource.PLAYERS, 1f, 1.4f);
            player.getCooldowns().addCooldown(this, 40);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return charge(stack) < MAX;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * charge(stack) / MAX);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xE04040;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.rupture.medpack").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Charge : " + charge(stack) + "%").withStyle(charge(stack) >= MAX ? ChatFormatting.GREEN : ChatFormatting.RED));
    }
}
