package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.SRPMain;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.BlockPos;

public class SRPPacketBiomeChangeBatch {
   public static final int MAX_ENTRIES = 1024;
   private List<Entry> entries = new ArrayList();

   public SRPPacketBiomeChangeBatch() {
   }

   public SRPPacketBiomeChangeBatch(List<Entry> entries) {
      this.entries = (List<Entry>)(entries.size() > 1024 ? new ArrayList(entries.subList(0, 1024)) : entries);
   }

   public static SRPPacketBiomeChangeBatch decode(PacketBuffer buf) {
      SRPPacketBiomeChangeBatch msg = new SRPPacketBiomeChangeBatch();
      int count = buf.readInt();
      msg.entries = new ArrayList(count);

      for(int i = 0; i < count; ++i) {
         int x = buf.readInt();
         int y = buf.readInt();
         int z = buf.readInt();
         boolean convert = buf.readBoolean();
         int type = buf.readInt();
         msg.entries.add(new Entry(x, y, z, convert, type));
      }

      return msg;
   }

   public static void encode(SRPPacketBiomeChangeBatch msg, PacketBuffer buf) {
      buf.writeInt(msg.entries.size());

      for(Entry e : msg.entries) {
         buf.writeInt(e.x);
         buf.writeInt(e.y);
         buf.writeInt(e.z);
         buf.writeBoolean(e.convert);
         buf.writeInt(e.type);
      }

   }

   public static class Entry {
      public int x;
      public int y;
      public int z;
      public boolean convert;
      public int type;

      public Entry() {
      }

      public Entry(int x, int y, int z, boolean convert, int type) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.convert = convert;
         this.type = type;
      }
   }

   public static void handle(SRPPacketBiomeChangeBatch message, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
         FMLCommonHandler.instance().getWorldThread(ctx.netHandler).enqueueWork(() -> this.handle(message, ctx));
      });
      ctx.setPacketHandled(true);
   }
}
