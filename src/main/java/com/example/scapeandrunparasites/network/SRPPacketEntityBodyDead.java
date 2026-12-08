package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

public class SRPPacketEntityBodyDead {
    private final int targetId;
    private final int partId;

    public SRPPacketEntityBodyDead(int target, int part) {
        this.targetId = target;
        this.partId = part;
    }

    public int getTargetId() {
        return this.targetId;
    }

    public int getPartId() {
        return this.partId;
    }

    public static void encode(SRPPacketEntityBodyDead msg, PacketBuffer buf) {
        buf.writeVarInt(msg.targetId);
        buf.writeVarInt(msg.partId);
    }

    public static SRPPacketEntityBodyDead decode(PacketBuffer buf) {
        return new SRPPacketEntityBodyDead(buf.readVarInt(), buf.readVarInt());
    }

    public static void handle(SRPPacketEntityBodyDead msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SRPClientPackets.handleEntityBodyDead(msg))
        );
        ctx.get().setPacketHandled(true);
    }
}
