package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

public class SRPPacketFog {
    private final float targetId;

    public SRPPacketFog(float target) {
        this.targetId = target;
    }

    public float getTargetId() {
        return this.targetId;
    }

    public static void encode(SRPPacketFog msg, PacketBuffer buf) {
        buf.writeFloat(msg.targetId);
    }

    public static SRPPacketFog decode(PacketBuffer buf) {
        return new SRPPacketFog(buf.readFloat());
    }

    public static void handle(SRPPacketFog msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SRPClientPackets.handleFog(msg))
        );
        ctx.get().setPacketHandled(true);
    }
}
