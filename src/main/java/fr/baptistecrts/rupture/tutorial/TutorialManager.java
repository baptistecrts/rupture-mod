package fr.baptistecrts.rupture.tutorial;

import com.mojang.brigadier.CommandDispatcher;
import fr.baptistecrts.rupture.RuptureMod;
import fr.baptistecrts.rupture.blockentity.BaseCoreBlockEntity;
import fr.baptistecrts.rupture.corp.CorpData;
import fr.baptistecrts.rupture.corp.Corporation;
import fr.baptistecrts.rupture.entity.VerminEntity;
import fr.baptistecrts.rupture.network.ModNetwork;
import fr.baptistecrts.rupture.network.TutorialPacket;
import fr.baptistecrts.rupture.registry.ModBlocks;
import fr.baptistecrts.rupture.registry.ModItems;
import fr.baptistecrts.rupture.util.CoreManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Suit la progression du tutoriel de chaque joueur, côté serveur. */
@Mod.EventBusSubscriber(modid = RuptureMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TutorialManager {
    private static final String KEY = "rupture_tuto";

    private TutorialManager() {}

    // ------------------------------------------------------------ données

    private static CompoundTag data(ServerPlayer p) {
        CompoundTag persisted = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        CompoundTag t = persisted.getCompound(KEY);
        persisted.put(KEY, t);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
        return t;
    }

    public static int step(ServerPlayer p) {
        return data(p).getInt("Step");
    }

    public static void flag(ServerPlayer p, String name) {
        data(p).putBoolean(name, true);
    }

    private static void inc(ServerPlayer p, String name) {
        CompoundTag t = data(p);
        t.putInt(name, t.getInt(name) + 1);
    }

    // ------------------------------------------------------------ conditions

    private static int count(ServerPlayer p, Item item) {
        int n = 0;
        for (ItemStack s : p.getInventory().items) if (s.is(item)) n += s.getCount();
        for (ItemStack s : p.getInventory().offhand) if (s.is(item)) n += s.getCount();
        return n;
    }

    private static BaseCoreBlockEntity nearestCore(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        BaseCoreBlockEntity best = null;
        double bd = 96 * 96;
        for (BaseCoreBlockEntity c : CoreManager.get(level).loadedCores(level)) {
            double d = c.getBlockPos().distSqr(p.blockPosition());
            if (d < bd) {
                bd = d;
                best = c;
            }
        }
        return best;
    }

    /** Renvoie {progression, objectif}. */
    private static int[] evaluate(ServerPlayer p, int step) {
        CompoundTag t = data(p);
        switch (step) {
            case 0 -> {
                BlockPos start = BlockPos.of(t.getLong("Start"));
                boolean moved = t.contains("Start") && start.distSqr(p.blockPosition()) > 9 * 9;
                return new int[]{moved || !t.contains("Start") ? 1 : 0, 1};
            }
            case 1 -> { return new int[]{count(p, ModItems.BASE_CORE.get()) > 0 ? 1 : 0, 1}; }
            case 2 -> { return new int[]{Math.min(8, count(p, Items.RAW_IRON)), 8}; }
            case 3 -> { return new int[]{t.getBoolean("placed_core") ? 1 : 0, 1}; }
            case 4 -> {
                BaseCoreBlockEntity c = nearestCore(p);
                return new int[]{c != null && c.getEnergy() > 0 ? 1 : 0, 1};
            }
            case 5 -> { return new int[]{t.getBoolean("placed_extractor") ? 1 : 0, 1}; }
            case 6 -> { return new int[]{Math.min(6, t.getInt("conveyors")), 6}; }
            case 7 -> { return new int[]{t.getBoolean("placed_smelter") ? Math.min(6, count(p, Items.IRON_INGOT)) : 0, 6}; }
            case 8 -> { return new int[]{t.getBoolean("placed_fabricator") ? Math.min(4, count(p, ModItems.PLAQUE_METAL.get())) : 0, 4}; }
            case 9 -> {
                CorpData d = CorpData.get(p.getServer());
                int sum = 0;
                for (Corporation c : Corporation.values()) sum += d.delivered(c);
                return new int[]{Math.min(20, sum), 20};
            }
            case 10 -> { return new int[]{t.getBoolean("wave") ? 1 : 0, 1}; }
            case 11 -> { return new int[]{Math.min(5, t.getInt("kills")), 5}; }
            case 12 -> { return new int[]{t.getBoolean("bought") ? 1 : 0, 1}; }
            case 13 -> { return new int[]{count(p, ModItems.PULSE_RIFLE.get()) > 0 ? 1 : 0, 1}; }
            case 14 -> { return new int[]{Math.min(4, count(p, ModItems.LINGOT_HELIONITE.get())), 4}; }
            case 15 -> {
                BaseCoreBlockEntity c = nearestCore(p);
                return new int[]{c != null && c.getCoreLevel() >= 2 ? 1 : 0, 1};
            }
            case 16 -> { return new int[]{t.getBoolean("graced") || CorpData.get(p.getServer()).graced() ? 1 : 0, 1}; }
            default -> { return new int[]{0, 0}; }
        }
    }

    private static void reward(ServerPlayer p, int step) {
        ItemStack r = switch (step) {
            case 2 -> new ItemStack(Items.COAL, 8);
            case 3 -> new ItemStack(ModItems.REPAIR_KIT.get());
            case 4 -> new ItemStack(ModItems.CONVEYOR.get(), 8);
            case 6 -> new ItemStack(ModItems.SMELTER.get());
            case 7 -> new ItemStack(ModItems.FABRICATOR.get());
            case 8 -> new ItemStack(ModItems.DISPATCHER.get());
            case 9 -> new ItemStack(ModItems.TERMINAL.get());
            case 10 -> new ItemStack(ModItems.MEDPACK.get());
            case 11 -> new ItemStack(ModItems.GRENADE.get(), 4);
            case 12 -> new ItemStack(ModItems.ENERGY_CELL.get(), 16);
            case 13 -> new ItemStack(ModItems.TURRET.get());
            case 14 -> new ItemStack(ModItems.CORE_MODULE.get());
            case 15 -> new ItemStack(ModItems.REPAIR_KIT.get(), 2);
            default -> ItemStack.EMPTY;
        };
        if (!r.isEmpty() && !p.getInventory().add(r)) p.drop(r, false);
    }

    public static void sync(ServerPlayer p, int event) {
        int step = step(p);
        int[] e = step < TutorialSteps.count() ? evaluate(p, step) : new int[]{0, 0};
        ModNetwork.sendTo(p, new TutorialPacket(step, e[0], e[1], event));
    }

    // ------------------------------------------------------------ événements

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer p)) return;
        if (p.tickCount % 20 != 0) return;
        CompoundTag t = data(p);
        int step = t.getInt("Step");
        if (step >= TutorialSteps.count()) return;
        if (step == 0 && !t.contains("Start")) t.putLong("Start", p.blockPosition().asLong());
        int[] e = evaluate(p, step);
        if (e[0] >= e[1]) {
            reward(p, step);
            t.putInt("Step", step + 1);
            sync(p, 2);
        } else if (e[0] != t.getInt("LastProgress")) {
            t.putInt("LastProgress", e[0]);
            sync(p, 0);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) sync(p, 1);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) sync(p, 0);
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        Block b = event.getPlacedBlock().getBlock();
        if (b == ModBlocks.BASE_CORE.get()) flag(p, "placed_core");
        else if (b == ModBlocks.EXTRACTOR.get() || b == ModBlocks.EXTRACTOR_MK2.get()) flag(p, "placed_extractor");
        else if (b == ModBlocks.CONVEYOR.get()) inc(p, "conveyors");
        else if (b == ModBlocks.SMELTER.get()) flag(p, "placed_smelter");
        else if (b == ModBlocks.FABRICATOR.get()) flag(p, "placed_fabricator");
    }

    @SubscribeEvent
    public static void onKill(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer p && event.getEntity() instanceof VerminEntity) inc(p, "kills");
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> d = event.getDispatcher();
        d.register(Commands.literal("tutoriel")
                .then(Commands.literal("passer").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    CompoundTag t = data(p);
                    t.putInt("Step", Math.min(TutorialSteps.count(), t.getInt("Step") + 1));
                    sync(p, 1);
                    return 1;
                }))
                .then(Commands.literal("recommencer").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    CompoundTag persisted = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
                    persisted.put(KEY, new CompoundTag());
                    p.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
                    sync(p, 1);
                    return 1;
                }))
                .then(Commands.literal("masquer").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    data(p).putInt("Step", TutorialSteps.count());
                    sync(p, 0);
                    ctx.getSource().sendSuccess(() -> Component.literal("Tutoriel masqué. /tutoriel recommencer pour le relancer."), false);
                    return 1;
                })));
    }
}
