package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.client.celestial.CelestialPhaseClient;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;

public class MsgSyncCelestialPhase {
   private int dim;
   private int phase;
   private long nightIndex;
   private String[] activeIds = new String[0];
   private String[] forcedIds = new String[0];

   public MsgSyncCelestialPhase() {
   }

   public MsgSyncCelestialPhase(int dim, int phase, long nightIndex, Set<String> active, Set<String> forced) {
      this.dim = dim;
      this.phase = phase;
      this.nightIndex = nightIndex;
      this.activeIds = active == null ? new String[0] : (String[])active.toArray(new String[0]);
      this.forcedIds = forced == null ? new String[0] : (String[])forced.toArray(new String[0]);
   }

   public static void encode(MsgSyncCelestialPhase msg, PacketBuffer buf) {
      buf.writeInt(msg.dim);
      buf.writeInt(msg.phase);
      buf.writeLong(msg.nightIndex);
      buf.writeInt(msg.activeIds.length);

      for(String s : msg.activeIds) {
         writeString(buf, s);
      }

      buf.writeInt(msg.forcedIds.length);

      for(String s : msg.forcedIds) {
         writeString(buf, s);
      }

   }

   public static MsgSyncCelestialPhase decode(PacketBuffer buf) {
      MsgSyncCelestialPhase msg = new MsgSyncCelestialPhase();
      msg.dim = buf.readInt();
      msg.phase = buf.readInt();
      msg.nightIndex = buf.readLong();
      int a = buf.readInt();
      msg.activeIds = new String[a];

      for(int i = 0; i < a; ++i) {
         msg.activeIds[i] = readString(buf);
      }

      int f = buf.readInt();
      msg.forcedIds = new String[f];

      for(int i = 0; i < f; ++i) {
         msg.forcedIds[i] = readString(buf);
      }

      return msg;
   }

   private static void writeString(ByteBuf buf, String s) {
      byte[] b = s.getBytes(StandardCharsets.UTF_8);
      buf.writeInt(b.length);
      buf.writeBytes(b);
   }

   private static String readString(ByteBuf buf) {
      int len = buf.readInt();
      byte[] b = new byte[len];
      buf.readBytes(b);
      return new String(b, StandardCharsets.UTF_8);
   }

   public static void handle(MsgSyncCelestialPhase msg, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
               Set<String> active = new HashSet();

               for(String s : msg.activeIds) {
                  active.add(s);
               }

               Set<String> forced = new HashSet();

               for(String s : msg.forcedIds) {
                  forced.add(s);
               }

               debug("applying to CelestialPhaseClient: dim=" + msg.dim + " phase=" + msg.phase + " night=" + msg.nightIndex + " active=" + active.size() + " forced=" + forced.size());
               CelestialPhaseClient.setServerNightState(msg.dim, msg.phase, msg.nightIndex, active, forced);
      });
      ctx.setPacketHandled(true);
   }
}
