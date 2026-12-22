package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.client.weather.SRPBlizzardDirectionClient;
import net.minecraft.client.Minecraft;

public class MsgSyncBlizzardReverse {
   private boolean reversed;

   public MsgSyncBlizzardReverse() {
   }

   public MsgSyncBlizzardReverse(boolean reversed) {
      this.reversed = reversed;
   }

   public static MsgSyncBlizzardReverse decode(PacketBuffer buf) {
      MsgSyncBlizzardReverse msg = new MsgSyncBlizzardReverse();
      msg.reversed = buf.readBoolean();
      return msg;
   }

   public static void encode(MsgSyncBlizzardReverse msg, PacketBuffer buf) {
      buf.writeBoolean(msg.reversed);
   }

   public static void handle(MsgSyncBlizzardReverse message, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
               SRPBlizzardDirectionClient.setReverseRequested(message.reversed);
      });
      ctx.setPacketHandled(true);
   }
}
