package fr.baptistecrts.rupture.menu;

import fr.baptistecrts.rupture.corp.CorpData;
import fr.baptistecrts.rupture.corp.Corporation;
import fr.baptistecrts.rupture.corp.Offers;
import fr.baptistecrts.rupture.registry.ModBlocks;
import fr.baptistecrts.rupture.registry.ModMenus;
import net.minecraft.ChatFormatting;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Terminal de corporation : dépense les points de données pour obtenir du matériel. */
public class TerminalMenu extends AbstractContainerMenu {
    public static final int DATA_SIZE = 2 + 2 * 4;
    private final ContainerLevelAccess access;
    private final ContainerData data;

    public TerminalMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        super(ModMenus.TERMINAL.get(), id);
        buf.readBlockPos();
        this.access = ContainerLevelAccess.NULL;
        this.data = new SimpleContainerData(DATA_SIZE);
        addDataSlots(data);
    }

    public TerminalMenu(int id, Inventory inv, ContainerLevelAccess access) {
        super(ModMenus.TERMINAL.get(), id);
        this.access = access;
        final net.minecraft.server.MinecraftServer server = inv.player.getServer();
        this.data = new ContainerData() {
            @Override
            public int get(int i) {
                if (server == null) return 0;
                CorpData d = CorpData.get(server);
                if (i == 0) return d.points() & 0x7FFF;
                if (i == 1) return (d.points() >> 15) & 0x7FFF;
                int c = (i - 2) % 4;
                Corporation corp = Corporation.byId(c);
                if (i < 6) return d.level(corp);
                return Corporation.progressPercent(d.delivered(corp));
            }

            @Override
            public void set(int i, int v) {}

            @Override
            public int getCount() {
                return DATA_SIZE;
            }
        };
        addDataSlots(data);
    }

    public int points() {
        return (data.get(0) & 0x7FFF) | ((data.get(1) & 0x7FFF) << 15);
    }

    public int level(Corporation c) {
        return data.get(2 + c.ordinal());
    }

    public int progress(Corporation c) {
        return data.get(6 + c.ordinal());
    }

    /** id = corporation * 10 + index de l'offre */
    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!(player instanceof ServerPlayer sp)) return false;
        Corporation corp = Corporation.byId(id / 10);
        List<Offers.Offer> offers = Offers.of(corp);
        int idx = id % 10;
        if (idx < 0 || idx >= offers.size()) return false;
        Offers.Offer offer = offers.get(idx);
        CorpData d = CorpData.get(sp.getServer());
        if (d.level(corp) < offer.level()) {
            sp.displayClientMessage(Component.literal("Confiance insuffisante auprès de " + corp.displayName).withStyle(ChatFormatting.RED), true);
            return false;
        }
        if (!d.spend(offer.cost())) {
            sp.displayClientMessage(Component.literal("Pas assez de points de données").withStyle(ChatFormatting.RED), true);
            return false;
        }
        fr.baptistecrts.rupture.tutorial.TutorialManager.flag(sp, "bought");
        ItemStack stack = offer.stack().get();
        if (!sp.getInventory().add(stack.copy())) sp.drop(stack.copy(), false);
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.PLAYERS, 0.6f, 0.8f);
        sp.displayClientMessage(Component.literal("Livraison reçue : " + stack.getCount() + "x " + stack.getHoverName().getString()).withStyle(corp.color), true);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.TERMINAL.get()) || access == ContainerLevelAccess.NULL;
    }
}
