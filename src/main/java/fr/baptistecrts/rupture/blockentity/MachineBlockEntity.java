package fr.baptistecrts.rupture.blockentity;

import fr.baptistecrts.rupture.util.CoreManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

/** Base des machines : accès à l'énergie du noyau le plus proche et sortie automatique d'objets. */
public abstract class MachineBlockEntity extends BlockEntity {
    @Nullable
    private BaseCoreBlockEntity cachedCore;
    private int coreCheck = 0;

    protected MachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Nullable
    public BaseCoreBlockEntity core() {
        if (!(level instanceof ServerLevel sl)) return null;
        if (coreCheck-- <= 0 || cachedCore == null || cachedCore.isRemoved() || !cachedCore.isActive()) {
            coreCheck = 60;
            cachedCore = CoreManager.get(sl).findCoreFor(sl, worldPosition);
        }
        return cachedCore;
    }

    public boolean consume(int fe) {
        BaseCoreBlockEntity c = core();
        return c != null && c.tryConsume(fe);
    }

    public boolean hasCore() {
        return core() != null;
    }

    /** Essaie de pousser une pile vers le bloc voisin dans la direction donnée. Renvoie le reste. */
    protected ItemStack pushTo(Direction dir, ItemStack stack) {
        if (level == null || stack.isEmpty()) return stack;
        BlockEntity target = level.getBlockEntity(worldPosition.relative(dir));
        if (target == null) return stack;
        IItemHandler handler = target.getCapability(ForgeCapabilities.ITEM_HANDLER, dir.getOpposite()).orElse(null);
        if (handler == null) return stack;
        return ItemHandlerHelper.insertItemStacked(handler, stack, false);
    }
}
