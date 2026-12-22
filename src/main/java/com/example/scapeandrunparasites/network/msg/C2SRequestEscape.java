package com.example.scapeandrunparasites.network.msg;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class C2SRequestEscape {
    public static void encode(C2SRequestEscape msg, PacketBuffer buf) {
    }

    public static C2SRequestEscape decode(PacketBuffer buf) {
        return new C2SRequestEscape();
    }

    public static void handle(C2SRequestEscape msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayerEntity player = ctx.get().getSender();
            if (player != null) {
                CompoundNBT data = player.getPersistentData();
                CompoundNBT persisted = data.getCompound(PlayerEntity.PERSISTED_NBT_TAG);
                persisted.putBoolean("srp_escape_pending", true);
                data.put(PlayerEntity.PERSISTED_NBT_TAG, persisted);
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
