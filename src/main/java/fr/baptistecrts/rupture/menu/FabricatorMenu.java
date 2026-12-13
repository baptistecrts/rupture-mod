package fr.baptistecrts.rupture.menu;

import fr.baptistecrts.rupture.blockentity.ProcessingBlockEntity;
import fr.baptistecrts.rupture.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

public class FabricatorMenu extends MachineMenu {
    public FabricatorMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, (ProcessingBlockEntity) inv.player.level().getBlockEntity(buf.readBlockPos()), new SimpleContainerData(3));
    }

    public FabricatorMenu(int id, Inventory inv, ProcessingBlockEntity be, ContainerData data) {
        super(ModMenus.FABRICATOR.get(), id, inv, be, data, new int[][]{{38, 35}, {62, 35}}, new int[]{120, 35});
    }
}
