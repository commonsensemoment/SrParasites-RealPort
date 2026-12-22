package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.client.world.SRPClientStarWorldState;
import net.minecraft.client.Minecraft;

public class MsgSyncStarType {
   private int starType;

   public MsgSyncStarType() {
   }

   public MsgSyncStarType(int starType) {
      this.starType = starType;
   }

   public static MsgSyncStarType decode(PacketBuffer buf) {
      MsgSyncStarType msg = new MsgSyncStarType();
      msg.starType = buf.readInt();
      return msg;
   }

   public static void encode(MsgSyncStarType msg, PacketBuffer buf) {
      buf.writeInt(msg.starType);
   }

   public static void handle(MsgSyncStarType message, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
               SRPClientStarWorldState.setStarType(message.starType);
      });
      ctx.setPacketHandled(true);
   }
}
