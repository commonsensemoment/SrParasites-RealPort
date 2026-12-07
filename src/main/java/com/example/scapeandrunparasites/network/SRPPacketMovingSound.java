package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

public class SRPPacketMovingSound {
    private final int evPhase;
    private final float v;

    public SRPPacketMovingSound(int phase) {
        this(phase, 1.0F);
    }

    public SRPPacketMovingSound(int phase, float volum) {
        this.evPhase = phase;
        this.v = volum;
    }

    public static void encode(SRPPacketMovingSound msg, PacketBuffer buf) {
        buf.writeInt(msg.evPhase);
        buf.writeFloat(msg.v);
    }

    public static SRPPacketMovingSound decode(PacketBuffer buf) {
        return new SRPPacketMovingSound(buf.readInt(), buf.readFloat());
    }

    public static void handle(SRPPacketMovingSound msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> handleClient(msg))
        );
        ctx.get().setPacketHandled(true);
    }

    private static void handleClient(SRPPacketMovingSound msg) {
        // TODO: Play moving sound for (msg.evPhase, msg.v) once client moving sound handler is ported
    }
}
