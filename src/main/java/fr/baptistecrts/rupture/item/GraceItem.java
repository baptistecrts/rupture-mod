package fr.baptistecrts.rupture.item;

import fr.baptistecrts.rupture.corp.CorpData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.core.particles.ParticleTypes;

/** Ordre de grâce : l'objectif final. L'utiliser termine la peine de tous les condamnés. */
public class GraceItem extends TooltipItem {
    public GraceItem(Properties props) {
        super(props.stacksTo(1).rarity(Rarity.EPIC), "ordre_de_grace");
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel sl) {
            CorpData.get(sl.getServer()).setGraced();
            if (player instanceof ServerPlayer spl) fr.baptistecrts.rupture.tutorial.TutorialManager.flag(spl, "graced");
            for (ServerPlayer p : sl.getServer().getPlayerList().getPlayers()) {
                p.connection.send(new ClientboundSetTitlesAnimationPacket(20, 140, 40));
                p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("Les corporations te rendent ta liberté.").withStyle(ChatFormatting.GRAY)));
                p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("PEINE PURGÉE").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)));
                p.sendSystemMessage(Component.literal("[Commandement] " + player.getName().getString() + " a obtenu l'Ordre de grâce. Bravo, vous êtes libres !").withStyle(ChatFormatting.GOLD));
                sl.playSound(null, p.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1f, 1f);
            }
            sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1, player.getZ(), 80, 0.6, 1.0, 0.6, 0.3);
            if (!player.isCreative()) stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
