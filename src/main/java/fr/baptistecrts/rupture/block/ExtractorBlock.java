package fr.baptistecrts.rupture.block;

import fr.baptistecrts.rupture.blockentity.ExtractorBlockEntity;
import fr.baptistecrts.rupture.registry.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class ExtractorBlock extends MachineBlock {
    public final int tier;

    public ExtractorBlock(Properties props, int tier) {
        super(props);
        this.tier = tier;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState below = ctx.getLevel().getBlockState(ctx.getClickedPos().below());
        if (!(below.getBlock() instanceof DepositBlock)) {
            if (ctx.getPlayer() != null && !ctx.getLevel().isClientSide) {
                ctx.getPlayer().displayClientMessage(Component.literal("L'extracteur doit être posé sur un gisement !").withStyle(ChatFormatting.RED), true);
            }
            return null;
        }
        return super.getStateForPlacement(ctx);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ExtractorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.EXTRACTOR.get(), ExtractorBlockEntity::serverTick);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof ExtractorBlockEntity be) {
            ItemStack taken = be.takeAll();
            if (!taken.isEmpty()) {
                if (!player.getInventory().add(taken)) player.drop(taken, false);
            }
            player.displayClientMessage(be.status(), true);
        }
        return InteractionResult.CONSUME;
    }
}
