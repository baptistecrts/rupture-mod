package fr.baptistecrts.rupture.block;

import fr.baptistecrts.rupture.blockentity.DispatcherBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import java.util.function.BiFunction;
import java.util.function.Supplier;

public class DispatcherBlock extends SimpleMachineBlock<DispatcherBlockEntity> {
    public static final IntegerProperty CORP = IntegerProperty.create("corp", 0, 3);

    public DispatcherBlock(Properties props, Supplier<BlockEntityType<DispatcherBlockEntity>> type, BiFunction<BlockPos, BlockState, DispatcherBlockEntity> factory) {
        super(props, type, factory);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CORP);
    }
}
