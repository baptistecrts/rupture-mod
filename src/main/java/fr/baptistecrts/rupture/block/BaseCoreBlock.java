package fr.baptistecrts.rupture.block;

import fr.baptistecrts.rupture.blockentity.BaseCoreBlockEntity;
import fr.baptistecrts.rupture.registry.ModBlockEntities;
import fr.baptistecrts.rupture.registry.ModItems;
import fr.baptistecrts.rupture.util.CoreManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class BaseCoreBlock extends BaseEntityBlock {
    public BaseCoreBlock(Properties props) {
        super(props);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BaseCoreBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.BASE_CORE.get(), BaseCoreBlockEntity::serverTick);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level instanceof ServerLevel sl) {
            CoreManager.get(sl).add(pos);
            if (level.getBlockEntity(pos) instanceof BaseCoreBlockEntity core) core.showRing();
            if (placer instanceof Player p) {
                p.sendSystemMessage(Component.literal("[Base] Noyau activé. Tout ce qui est dans le cercle bleu est protégé de la Rupture et alimenté en énergie.").withStyle(ChatFormatting.AQUA));
            }
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel sl) {
            CoreManager.get(sl).remove(pos);
        }
        super.onRemove(state, level, pos, newState, moving);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof BaseCoreBlockEntity core)) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        if (held.is(ModItems.CORE_MODULE.get())) {
            if (core.upgrade()) {
                if (!player.isCreative()) held.shrink(1);
                level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1f, 1.2f);
                core.showRing();
                player.sendSystemMessage(Component.literal("[Base] Noyau amélioré au niveau " + core.getCoreLevel() + " : rayon " + core.radius() + " blocs.").withStyle(ChatFormatting.AQUA));
            } else {
                player.displayClientMessage(Component.literal("Le noyau est déjà au niveau maximum.").withStyle(ChatFormatting.GRAY), true);
            }
            return InteractionResult.CONSUME;
        }
        if (held.is(ModItems.REPAIR_KIT.get())) {
            if (core.getHealth() < core.maxHealth()) {
                core.repair(150);
                if (!player.isCreative()) held.shrink(1);
                level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.8f, 1.3f);
                if (core.getHealth() == core.maxHealth() || core.isActive()) {
                    level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1f, 1f);
                }
            }
            player.displayClientMessage(Component.literal("Intégrité du noyau : " + core.getHealth() + "/" + core.maxHealth()).withStyle(ChatFormatting.GREEN), true);
            return InteractionResult.CONSUME;
        }
        core.showRing();
        String status = core.isActive() ? "EN LIGNE" : "HORS SERVICE";
        player.sendSystemMessage(Component.literal("=== Noyau de base (niveau " + core.getCoreLevel() + ") ===").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD));
        player.sendSystemMessage(Component.literal("État : " + status + "  |  Intégrité : " + core.getHealth() + "/" + core.maxHealth())
                .withStyle(core.isActive() ? ChatFormatting.GREEN : ChatFormatting.RED));
        player.sendSystemMessage(Component.literal("Énergie : " + core.getEnergy() + " / " + core.maxEnergy() + " FE  |  Rayon : " + core.radius() + " blocs").withStyle(ChatFormatting.YELLOW));
        return InteractionResult.CONSUME;
    }
}
