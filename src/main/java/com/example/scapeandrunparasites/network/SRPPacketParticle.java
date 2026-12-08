package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

public class SRPPacketParticle {
    private final double x;
    private final double y;
    private final double z;
    private final float width;
    private final float height;
    private final byte type;

    public SRPPacketParticle(double xx, double yy, double zz, float width, float height, byte particleType) {
        this.x = xx;
        this.y = yy;
        this.z = zz;
        this.width = width;
        this.height = height;
        this.type = particleType;
    }

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }

    public double getZ() {
        return this.z;
    }

    public float getWidth() {
        return this.width;
    }

    public float getHeight() {
        return this.height;
    }

    public byte getParticleType() {
        return this.type;
    }

    public static void encode(SRPPacketParticle msg, PacketBuffer buf) {
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
        buf.writeFloat(msg.width);
        buf.writeFloat(msg.height);
        buf.writeByte(msg.type);
    }

    public static SRPPacketParticle decode(PacketBuffer buf) {
        return new SRPPacketParticle(
                buf.readDouble(),
                buf.readDouble(),
                buf.readDouble(),
                buf.readFloat(),
                buf.readFloat(),
                buf.readByte()
        );
    }

    public static void handle(SRPPacketParticle msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> SRPClientPackets.handleParticle(msg))
        );
        ctx.get().setPacketHandled(true);
    }
}
