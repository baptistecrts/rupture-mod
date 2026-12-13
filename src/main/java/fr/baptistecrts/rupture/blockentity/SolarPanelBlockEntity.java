package fr.baptistecrts.rupture.blockentity;

import fr.baptistecrts.rupture.block.SimpleMachineBlock;
import fr.baptistecrts.rupture.registry.ModBlockEntities;
import fr.baptistecrts.rupture.util.RuptureClock;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

/** Panneau solaire : produit le jour, en surrégime pendant la Rupture. */
public class SolarPanelBlockEntity extends MachineBlockEntity implements SimpleMachineBlock.Interactive {
    private int lastRate = 0;

    public SolarPanelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOLAR_PANEL.get(), pos, state);
    }

    private int rate() {
        if (level == null || !level.canSeeSky(worldPosition.above())) return 0;
        if (RuptureClock.phase(level.getDayTime()) == RuptureClock.Phase.WAVE) return 60;
        if (!level.isDay()) return 0;
        return level.isRaining() ? 4 : 10;
    }

    @Override
    public void serverTick() {
        if (level == null || level.getGameTime() % 20 != 0) return;
        lastRate = rate();
        if (lastRate > 0) {
            BaseCoreBlockEntity core = core();
            if (core != null) core.insertEnergy(lastRate * 20);
        }
    }

    @Override
    public InteractionResult onUse(Player player, InteractionHand hand) {
        String msg = !hasCore() ? "Panneau solaire : hors de portée d'un noyau" : "Panneau solaire : +" + rate() + " FE/t";
        player.displayClientMessage(Component.literal(msg).withStyle(hasCore() ? ChatFormatting.YELLOW : ChatFormatting.RED), true);
        return InteractionResult.CONSUME;
    }
}
