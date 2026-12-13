package fr.baptistecrts.rupture.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Synchronise l'objectif du tutoriel vers le client. event : 0 = mise à jour, 1 = nouvel objectif, 2 = objectif accompli. */
public record TutorialPacket(int step, int progress, int target, int event) {
    public static void encode(TutorialPacket p, FriendlyByteBuf buf) {
        buf.writeVarInt(p.step);
        buf.writeVarInt(p.progress);
        buf.writeVarInt(p.target);
        buf.writeByte(p.event);
    }

    public static TutorialPacket decode(FriendlyByteBuf buf) {
        return new TutorialPacket(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readByte());
    }

    public static void handle(TutorialPacket p, Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> fr.baptistecrts.rupture.client.ClientTutorial.receive(p.step, p.progress, p.target, p.event));
        ctx.get().setPacketHandled(true);
    }
}
