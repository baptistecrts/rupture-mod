package fr.baptistecrts.rupture.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

import java.util.function.Supplier;

/** Gisement inépuisable : on peut le miner (il reste en place) ou poser un extracteur dessus. */
public class DepositBlock extends Block {
    private final Supplier<? extends ItemLike> resource;

    public DepositBlock(Properties props, Supplier<? extends ItemLike> resource) {
        super(props);
        this.resource = resource;
    }

    public ItemStack resource(int count) {
        return new ItemStack(resource.get(), count);
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
        if (player.isCreative()) {
            return super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
        }
        if (!level.isClientSide && player.hasCorrectToolForDrops(state)) {
            Block.popResource(level, pos.above(), resource(1 + level.random.nextInt(2)));
            level.levelEvent(2001, pos, Block.getId(state));
            player.getMainHandItem().hurtAndBreak(1, player, p -> p.broadcastBreakEvent(net.minecraft.world.entity.EquipmentSlot.MAINHAND));
        }
        return false;
    }
}
