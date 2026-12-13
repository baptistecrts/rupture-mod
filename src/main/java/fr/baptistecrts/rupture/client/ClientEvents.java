package fr.baptistecrts.rupture.client;

import fr.baptistecrts.rupture.RuptureMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Esquive (touche Alt gauche par défaut) : un bond rapide dans la direction du mouvement. */
@Mod.EventBusSubscriber(modid = RuptureMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientEvents {
    private static int cooldown = 0;

    private ClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (cooldown > 0) cooldown--;
        ClientTutorial.tick();
        while (ClientSetup.DASH.consumeClick()) {
            if (p == null || cooldown > 0 || p.isSpectator() || p.getAbilities().flying || p.getFoodData().getFoodLevel() <= 6) continue;
            float fwd = p.input.forwardImpulse, side = p.input.leftImpulse;
            if (Math.abs(fwd) < 0.01F && Math.abs(side) < 0.01F) fwd = 1.0F;
            double yaw = Math.toRadians(p.getYRot());
            double dx = -Math.sin(yaw) * fwd + Math.cos(yaw) * side;
            double dz = Math.cos(yaw) * fwd + Math.sin(yaw) * side;
            Vec3 dir = new Vec3(dx, 0, dz).normalize().scale(p.onGround() ? 1.25 : 0.8);
            p.setDeltaMovement(dir.x, p.onGround() ? 0.22 : Math.max(p.getDeltaMovement().y, 0.05), dir.z);
            p.playSound(SoundEvents.PHANTOM_FLAP, 0.6F, 1.6F);
            for (int i = 0; i < 8; i++) {
                p.level().addParticle(ParticleTypes.CLOUD, p.getX(), p.getY() + 0.2, p.getZ(), -dir.x * 0.1, 0.02, -dir.z * 0.1);
            }
            cooldown = 30;
        }
    }
}
