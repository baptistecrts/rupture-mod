package fr.baptistecrts.rupture.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiFunction;
import java.util.function.Supplier;

/** Bloc de machine sans interface : le clic droit est géré par l'entité de bloc. */
public class SimpleMachineBlock<E extends BlockEntity & SimpleMachineBlock.Interactive> extends MachineBlock {
    public interface Interactive {
        InteractionResult onUse(Player player, InteractionHand hand);

        void serverTick();
    }

    private final Supplier<BlockEntityType<E>> type;
    private final BiFunction<BlockPos, BlockState, E> factory;

    public SimpleMachineBlock(Properties props, Supplier<BlockEntityType<E>> type, BiFunction<BlockPos, BlockState, E> factory) {
        super(props);
        this.type = type;
        this.factory = factory;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return factory.apply(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> t) {
        if (level.isClientSide) return null;
        return createTickerHelper(t, type.get(), (lvl, pos, st, be) -> be.serverTick());
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof Interactive i) return i.onUse(player, hand);
        return InteractionResult.PASS;
    }
}
