package fr.baptistecrts.rupture.event;

import fr.baptistecrts.rupture.Config;
import fr.baptistecrts.rupture.RuptureMod;
import fr.baptistecrts.rupture.blockentity.BaseCoreBlockEntity;
import fr.baptistecrts.rupture.entity.VerminEntity;
import fr.baptistecrts.rupture.registry.ModBlocks;
import fr.baptistecrts.rupture.registry.ModEntities;
import fr.baptistecrts.rupture.util.CoreManager;
import fr.baptistecrts.rupture.util.RuptureClock;
import fr.baptistecrts.rupture.util.RuptureClock.Phase;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/** La Rupture stellaire : alerte, vague de feu, fragments ardents et assauts de vermines. */
@Mod.EventBusSubscriber(modid = RuptureMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RuptureHandler {
    private static Phase lastPhase = null;
    private static int assaultCountdown = -1;
    private static long lastNightChecked = -1;

    private RuptureHandler() {}

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD) return;
        if (level.getGameTime() % 20 != 0) return;

        long time = level.getDayTime();
        Phase phase = RuptureClock.phase(time);
        if (lastPhase == null) lastPhase = phase;
        if (phase != lastPhase) {
            onPhaseChange(level, lastPhase, phase);
            lastPhase = phase;
        }

        if (phase == Phase.WARNING) warningTick(level, time);
        else if (phase == Phase.WAVE) waveTick(level, time);

        if (assaultCountdown > 0) {
            assaultCountdown -= 20;
            if (assaultCountdown <= 0) {
                assaultCountdown = -1;
                launchAssault(level, true);
            }
        }

        long day = time / 24000L;
        if (Config.ASSAULTS.get() && time % 24000L >= 13000 && day != lastNightChecked) {
            lastNightChecked = day;
            if (day >= 1 && level.random.nextDouble() < Config.NIGHT_ASSAULT_CHANCE.get()) launchAssault(level, false);
        }
    }

    // ------------------------------------------------------------ protection

    public static boolean isSheltered(ServerLevel level, ServerPlayer p) {
        BlockPos head = BlockPos.containing(p.getX(), p.getEyeY(), p.getZ());
        return !level.canSeeSky(head) || CoreManager.isProtected(level, p.blockPosition());
    }

    private static List<ServerPlayer> surfacePlayers(ServerLevel level) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer p : level.players()) if (!p.isSpectator()) out.add(p);
        return out;
    }

    // ------------------------------------------------------------ phases

    private static void title(ServerPlayer p, String title, ChatFormatting tc, String sub, ChatFormatting sc, int stay) {
        p.connection.send(new ClientboundSetTitlesAnimationPacket(8, stay, 20));
        p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(sub).withStyle(sc)));
        p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(title).withStyle(tc, ChatFormatting.BOLD)));
    }

    private static void sound(ServerPlayer p, SoundEvent s, float vol, float pitch) {
        p.playNotifySound(s, SoundSource.MASTER, vol, pitch);
    }

    private static void onPhaseChange(ServerLevel level, Phase from, Phase to) {
        List<ServerPlayer> players = surfacePlayers(level);
        if (to == Phase.WARNING) {
            for (ServerPlayer p : players) {
                title(p, "⚠ RUPTURE IMMINENTE ⚠", ChatFormatting.RED,
                        "Vague de feu dans " + RuptureClock.format(RuptureClock.warning()) + " : abrite-toi dans ta base !", ChatFormatting.GOLD, 70);
                sound(p, SoundEvents.BELL_BLOCK, 1f, 0.5f);
                sound(p, SoundEvents.ELDER_GUARDIAN_CURSE, 0.5f, 0.6f);
            }
        } else if (to == Phase.WAVE) {
            level.setWeatherParameters(6000, 0, false, false);
            for (ServerPlayer p : players) {
                title(p, "☀ RUPTURE STELLAIRE ☀", ChatFormatting.DARK_RED, "Tout ce qui est dehors brûle !", ChatFormatting.GOLD, 50);
                sound(p, SoundEvents.WITHER_SPAWN, 0.6f, 0.7f);
            }
        } else if (from == Phase.WAVE) {
            for (ServerPlayer p : players) {
                if (p.isAlive() && isSheltered(level, p)) fr.baptistecrts.rupture.tutorial.TutorialManager.flag(p, "wave");
                title(p, "La vague est passée", ChatFormatting.GREEN, "Des fragments ardents sont tombés... et les vermines approchent.", ChatFormatting.YELLOW, 60);
            }
            if (Config.METEORS.get()) {
                for (int i = 0; i < players.size() && i < 4; i++) meteor(level, players.get(i));
            }
            if (Config.ASSAULTS.get()) assaultCountdown = 1200;
        }
    }

    private static void warningTick(ServerLevel level, long time) {
        long left = RuptureClock.ticksUntilWave(time);
        for (ServerPlayer p : surfacePlayers(level)) {
            boolean safe = isSheltered(level, p);
            p.displayClientMessage(Component.literal((safe ? "✔ À l'abri" : "☀ À découvert ! Rejoins ta base ou un toit opaque")
                    + "  |  Rupture dans " + RuptureClock.format(left)).withStyle(safe ? ChatFormatting.GREEN : ChatFormatting.GOLD), true);
            if (left <= 200) sound(p, SoundEvents.NOTE_BLOCK_BASS.value(), 0.8f, 0.5f);
        }
    }

    private static void waveTick(ServerLevel level, long time) {
        float dmg = Config.WAVE_DAMAGE.get().floatValue();
        for (ServerPlayer p : surfacePlayers(level)) {
            boolean safe = isSheltered(level, p);
            if (safe) {
                p.displayClientMessage(Component.literal("✔ Protégé. Reste à l'abri encore " + RuptureClock.format(RuptureClock.ticksLeftInWave(time))).withStyle(ChatFormatting.GREEN), true);
            } else if (!p.isCreative()) {
                p.displayClientMessage(Component.literal("☀ TU BRÛLES ! METS-TOI À L'ABRI ☀").withStyle(ChatFormatting.RED, ChatFormatting.BOLD), true);
                p.setSecondsOnFire(3);
                p.hurt(p.damageSources().inFire(), dmg);
                level.sendParticles(ParticleTypes.FLAME, p.getX(), p.getY() + 1, p.getZ(), 12, 0.6, 1.0, 0.6, 0.02);
            }
            if (Config.SCORCH_GROUND.get()) scorch(level, p.blockPosition(), level.random);
        }
    }

    // ------------------------------------------------------------ sol brûlé

    private static void scorch(ServerLevel level, BlockPos center, RandomSource r) {
        for (int k = 0; k < 10; k++) {
            int x = center.getX() + r.nextInt(41) - 20;
            int z = center.getZ() + r.nextInt(41) - 20;
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
            BlockPos pos = new BlockPos(x, y, z);
            if (!level.isLoaded(pos) || CoreManager.isProtected(level, pos)) continue;
            BlockState state = level.getBlockState(pos);
            if (state.is(BlockTags.LEAVES)) {
                if (r.nextInt(3) == 0) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                continue;
            }
            if (state.getFluidState().isEmpty() && (state.is(BlockTags.FLOWERS) || state.is(Blocks.GRASS) || state.is(Blocks.TALL_GRASS)
                    || state.is(Blocks.FERN) || state.is(Blocks.LARGE_FERN) || state.is(Blocks.DEAD_BUSH))) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                if (r.nextInt(4) == 0) level.setBlock(pos, Blocks.FIRE.defaultBlockState(), 3);
                pos = pos.below();
                state = level.getBlockState(pos);
            }
            if (state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.PODZOL) || state.is(Blocks.MYCELIUM) || state.is(Blocks.MOSS_BLOCK)) {
                level.setBlock(pos, (r.nextBoolean() ? Blocks.COARSE_DIRT : Blocks.DIRT).defaultBlockState(), 3);
            }
        }
    }

    // ------------------------------------------------------------ fragments ardents

    private static void meteor(ServerLevel level, ServerPlayer p) {
        RandomSource r = level.random;
        double a = r.nextDouble() * Math.PI * 2;
        double d = 18 + r.nextDouble() * 24;
        int x = (int) Math.floor(p.getX() + Math.cos(a) * d);
        int z = (int) Math.floor(p.getZ() + Math.sin(a) * d);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
        BlockPos c = new BlockPos(x, y, z);
        if (!level.isLoaded(c) || CoreManager.isProtected(level, c)) return;
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-2, -2, -2), c.offset(2, 0, 2))) {
            BlockState s = level.getBlockState(q);
            if (s.isAir() || s.getDestroySpeed(level, q) < 0 || level.getBlockEntity(q) != null) continue;
            if (q.distSqr(c) <= 5) level.setBlock(q, ModBlocks.BURNING_ROCK.get().defaultBlockState(), 3);
            else if (r.nextInt(3) > 0) level.setBlock(q, Blocks.MAGMA_BLOCK.defaultBlockState(), 3);
        }
        level.setBlock(c.above(), ModBlocks.BURNING_ROCK.get().defaultBlockState(), 3);
        level.setBlock(c.above(2), Blocks.FIRE.defaultBlockState(), 3);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, x + 0.5, y + 1.5, z + 0.5, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.LAVA, x + 0.5, y + 1.5, z + 0.5, 30, 1.5, 1.0, 1.5, 0.2);
        level.playSound(null, c, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 4f, 0.6f);
        for (ServerPlayer o : level.players()) {
            o.sendSystemMessage(Component.literal("[Rupture] ").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD)
                    .append(Component.literal("Un fragment ardent (cristaux d'hélionite) est tombé en ").withStyle(ChatFormatting.YELLOW))
                    .append(Component.literal("X " + x + "  Y " + (y + 1) + "  Z " + z).withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD)));
        }
    }

    // ------------------------------------------------------------ assauts de vermines

    public static int launchAssault(ServerLevel level, boolean big) {
        int launched = 0;
        long day = level.getDayTime() / 24000L;
        for (BaseCoreBlockEntity core : CoreManager.get(level).loadedCores(level)) {
            if (!core.isActive()) continue;
            BlockPos cp = core.getBlockPos();
            boolean someoneNear = false;
            for (ServerPlayer p : level.players()) {
                if (p.distanceToSqr(cp.getX(), cp.getY(), cp.getZ()) < 96 * 96) someoneNear = true;
            }
            if (!someoneNear) continue;
            int count = Config.ASSAULT_BASE_SIZE.get() + core.getCoreLevel() * 2 + (int) Math.min(8, day / 4);
            if (!big) count = Math.max(2, count / 2);
            int spawned = 0;
            for (int i = 0; i < count; i++) {
                EntityType<? extends VerminEntity> type = (i % 5 == 4) ? ModEntities.BROYEUR.get()
                        : (i % 3 == 2 ? ModEntities.CRACHEUR.get() : ModEntities.RAMPANT.get());
                double a = level.random.nextDouble() * Math.PI * 2;
                double dist = core.radius() + 10 + level.random.nextInt(10);
                int x = (int) Math.floor(cp.getX() + Math.cos(a) * dist);
                int z = (int) Math.floor(cp.getZ() + Math.sin(a) * dist);
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                BlockPos sp = new BlockPos(x, y, z);
                if (!level.isLoaded(sp) || !level.getFluidState(sp.below()).isEmpty()) continue;
                VerminEntity v = type.create(level);
                if (v == null) continue;
                v.moveTo(x + 0.5, y, z + 0.5, level.random.nextFloat() * 360F, 0);
                v.finalizeSpawn(level, level.getCurrentDifficultyAt(sp), MobSpawnType.EVENT, null, null);
                v.setCorePos(cp);
                level.addFreshEntity(v);
                level.sendParticles(ParticleTypes.SQUID_INK, x + 0.5, y + 0.5, z + 0.5, 10, 0.4, 0.3, 0.4, 0.02);
                spawned++;
            }
            launched += spawned;
            if (spawned > 0) {
                for (ServerPlayer p : level.players()) {
                    if (p.distanceToSqr(cp.getX(), cp.getY(), cp.getZ()) < 128 * 128) {
                        title(p, "⚠ ASSAUT DE VERMINES ⚠", ChatFormatting.DARK_PURPLE, spawned + " vermines foncent sur ton noyau. Défends-le !", ChatFormatting.LIGHT_PURPLE, 50);
                        sound(p, SoundEvents.RAVAGER_ROAR, 0.7f, 1.4f);
                    }
                }
            }
        }
        return launched;
    }
}
