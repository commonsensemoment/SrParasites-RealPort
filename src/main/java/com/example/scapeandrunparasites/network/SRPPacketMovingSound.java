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

    public int getEvPhase() {
        return this.evPhase;
    }

    public float getVolume() {
        return this.v;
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
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SRPClientPackets.handleMovingSound(msg))
        );
        ctx.get().setPacketHandled(true);
    }
}
