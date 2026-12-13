package fr.baptistecrts.rupture.event;

import com.mojang.brigadier.CommandDispatcher;
import fr.baptistecrts.rupture.RuptureMod;
import fr.baptistecrts.rupture.corp.CorpData;
import fr.baptistecrts.rupture.corp.Corporation;
import fr.baptistecrts.rupture.entity.VerminEntity;
import fr.baptistecrts.rupture.item.MedpackItem;
import fr.baptistecrts.rupture.registry.ModItems;
import fr.baptistecrts.rupture.util.RuptureClock;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = RuptureMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CommonEvents {
    private CommonEvents() {}

    // ------------------------------------------------------------ kit de départ

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        CompoundTag persisted = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (persisted.getBoolean("rupture_kit")) return;
        persisted.putBoolean("rupture_kit", true);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);

        Item guide = ForgeRegistries.ITEMS.getValue(new ResourceLocation("patchouli", "guide_book"));
        if (guide != null && guide != Items.AIR) {
            ItemStack book = new ItemStack(guide);
            book.getOrCreateTag().putString("patchouli:book", "rupture:guide");
            give(p, book);
        }
        give(p, new ItemStack(ModItems.BASE_CORE.get()));
        give(p, new ItemStack(ModItems.MINING_LASER.get()));
        give(p, new ItemStack(ModItems.MEDPACK.get()));
        give(p, new ItemStack(ModItems.EXTRACTOR.get(), 2));
        give(p, new ItemStack(ModItems.GENERATOR.get()));
        give(p, new ItemStack(ModItems.CONVEYOR.get(), 8));
        give(p, new ItemStack(Items.BREAD, 8));
        give(p, new ItemStack(Items.TORCH, 16));
        Item water = ForgeRegistries.ITEMS.getValue(new ResourceLocation("toughasnails", "purified_water_bottle"));
        if (water != null && water != Items.AIR) give(p, new ItemStack(water, 3));

        p.sendSystemMessage(Component.literal("[Commandement] ").withStyle(ChatFormatting.GOLD)
                .append(Component.literal("Condamné " + p.getName().getString() + ", bienvenue sur Hélion-4. Ta peine : produire pour les corporations.").withStyle(ChatFormatting.WHITE)));
        p.sendSystemMessage(Component.literal("[Commandement] ").withStyle(ChatFormatting.GOLD)
                .append(Component.literal("1) Pose ton NOYAU DE BASE près de gisements.  2) Lis le Manuel du Condamné (clic droit).").withStyle(ChatFormatting.WHITE)));
        p.sendSystemMessage(Component.literal("[Commandement] ").withStyle(ChatFormatting.GOLD)
                .append(Component.literal("La jauge en haut à droite indique la prochaine Rupture stellaire. Sois dans ta base quand elle frappe.").withStyle(ChatFormatting.RED)));
    }

    private static void give(ServerPlayer p, ItemStack s) {
        if (!p.getInventory().add(s)) p.drop(s, false);
    }

    // ------------------------------------------------------------ recharge du medpack

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof Player killer) || killer.level().isClientSide) return;
        if (!(event.getEntity() instanceof Enemy)) return;
        int amount = event.getEntity() instanceof VerminEntity ? 20 : 10;
        for (ItemStack s : killer.getInventory().items) {
            if (s.getItem() instanceof MedpackItem) MedpackItem.addCharge(s, amount);
        }
        for (ItemStack s : killer.getInventory().offhand) {
            if (s.getItem() instanceof MedpackItem) MedpackItem.addCharge(s, amount);
        }
    }

    // ------------------------------------------------------------ commandes

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> d = event.getDispatcher();
        d.register(Commands.literal("rupture")
                .executes(ctx -> {
                    ServerLevel level = ctx.getSource().getServer().overworld();
                    long t = level.getDayTime();
                    RuptureClock.Phase ph = RuptureClock.phase(t);
                    String msg = switch (ph) {
                        case WAVE -> "La Rupture est EN COURS ! Fin dans " + RuptureClock.format(RuptureClock.ticksLeftInWave(t));
                        case WARNING -> "Rupture IMMINENTE dans " + RuptureClock.format(RuptureClock.ticksUntilWave(t));
                        default -> "Prochaine Rupture stellaire dans " + RuptureClock.format(RuptureClock.ticksUntilWave(t));
                    };
                    ctx.getSource().sendSuccess(() -> Component.literal("[Rupture] " + msg).withStyle(ChatFormatting.GOLD), false);
                    CorpData data = CorpData.get(ctx.getSource().getServer());
                    StringBuilder sb = new StringBuilder("Points de données : " + data.points() + "  |  Confiance : ");
                    for (Corporation c : Corporation.values()) sb.append(c.displayName).append(" ").append(data.level(c)).append("  ");
                    ctx.getSource().sendSuccess(() -> Component.literal(sb.toString()).withStyle(ChatFormatting.GRAY), false);
                    return 1;
                })
                .then(Commands.literal("declencher").requires(s -> s.hasPermission(2)).executes(ctx -> {
                    ServerLevel level = ctx.getSource().getServer().overworld();
                    long t = level.getDayTime();
                    long until = RuptureClock.ticksUntilWave(t);
                    long target = t + Math.max(0, until - RuptureClock.warning() + 40);
                    level.setDayTime(target);
                    ctx.getSource().sendSuccess(() -> Component.literal("[Rupture] Alerte déclenchée.").withStyle(ChatFormatting.RED), true);
                    return 1;
                }))
                .then(Commands.literal("assaut").requires(s -> s.hasPermission(2)).executes(ctx -> {
                    int n = RuptureHandler.launchAssault(ctx.getSource().getServer().overworld(), true);
                    ctx.getSource().sendSuccess(() -> Component.literal("[Rupture] Assaut lancé : " + n + " vermines." + (n == 0 ? " (il faut un noyau actif près d'un joueur)" : "")).withStyle(ChatFormatting.DARK_PURPLE), true);
                    return 1;
                })));
    }
}
