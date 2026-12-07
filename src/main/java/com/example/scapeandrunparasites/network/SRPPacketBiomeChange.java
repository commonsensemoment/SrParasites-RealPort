package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.network.NetworkEvent;

public class SRPPacketBiomeChange {
    private final BlockPos blockPos;
    private final boolean convertToParasite;

    public SRPPacketBiomeChange(BlockPos pos, boolean convert) {
        this.blockPos = pos;
        this.convertToParasite = convert;
    }

    public static void encode(SRPPacketBiomeChange msg, PacketBuffer buf) {
        buf.writeInt(msg.blockPos.getX());
        buf.writeInt(msg.blockPos.getY());
        buf.writeInt(msg.blockPos.getZ());
        buf.writeBoolean(msg.convertToParasite);
    }

    public static SRPPacketBiomeChange decode(PacketBuffer buf) {
        return new SRPPacketBiomeChange(
                new BlockPos(buf.readInt(), buf.readInt(), buf.readInt()),
                buf.readBoolean()
        );
    }

    public static void handle(SRPPacketBiomeChange msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> handleClient(msg))
        );
        ctx.get().setPacketHandled(true);
    }

    private static void handleClient(SRPPacketBiomeChange msg) {
        // TODO: Call client biome spread handler (msg.blockPos, msg.convertToParasite) once Parasite biome / client proxy logic is ported
    }
}
