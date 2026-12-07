package com.example.scapeandrunparasites.network;

import com.example.scapeandrunparasites.item.ItemNodeColonyCompass;
import java.util.function.Supplier;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

public class SRPPacketCompass {
    private final int posX;
    private final int posY;
    private final int posZ;

    public SRPPacketCompass(int x, int y, int z) {
        this.posX = x;
        this.posY = y;
        this.posZ = z;
    }

    public static void encode(SRPPacketCompass msg, PacketBuffer buf) {
        buf.writeInt(msg.posX);
        buf.writeInt(msg.posY);
        buf.writeInt(msg.posZ);
    }

    public static SRPPacketCompass decode(PacketBuffer buf) {
        return new SRPPacketCompass(buf.readInt(), buf.readInt(), buf.readInt());
    }

    public static void handle(SRPPacketCompass msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> handleClient(msg))
        );
        ctx.get().setPacketHandled(true);
    }

    private static void handleClient(SRPPacketCompass msg) {
        ItemNodeColonyCompass.orig = new BlockPos(msg.posX, msg.posY, msg.posZ);
    }
}
