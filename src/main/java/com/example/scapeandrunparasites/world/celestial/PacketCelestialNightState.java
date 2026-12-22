package com.example.scapeandrunparasites.world.celestial;

import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.client.celestial.CelestialPhaseClient;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;

public class PacketCelestialNightState {
   private int dim;
   private int phase;
   private long nightIndex;
   private String[] active;
   private String[] forced;

   public PacketCelestialNightState() {
   }

   public PacketCelestialNightState(int dim, int phase, long nightIndex, Set<String> active, Set<String> forced) {
      this.dim = dim;
      this.phase = phase;
      this.nightIndex = nightIndex;
      this.active = (String[])active.toArray(new String[0]);
      this.forced = (String[])forced.toArray(new String[0]);
   }

   public static void encode(PacketCelestialNightState msg, PacketBuffer buf) {
      buf.writeInt(msg.dim);
      buf.writeInt(msg.phase);
      buf.writeLong(msg.nightIndex);
      buf.writeInt(msg.active.length);

      for(String s : msg.active) {
         writeString(buf, s);
      }

      buf.writeInt(msg.forced.length);

      for(String s : msg.forced) {
         writeString(buf, s);
      }

   }

   public static PacketCelestialNightState decode(PacketBuffer buf) {
      PacketCelestialNightState msg = new PacketCelestialNightState();
      msg.dim = buf.readInt();
      msg.phase = buf.readInt();
      msg.nightIndex = buf.readLong();
      int a = buf.readInt();
      msg.active = new String[a];

      for(int i = 0; i < a; ++i) {
         msg.active[i] = readString(buf);
      }

      int f = buf.readInt();
      msg.forced = new String[f];

      for(int i = 0; i < f; ++i) {
         msg.forced[i] = readString(buf);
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

   public static void handle(PacketCelestialNightState msg, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
            Set<String> a = new HashSet();

            for(String s : msg.active) {
               a.add(s);
            }

            Set<String> f = new HashSet();

            for(String s : msg.forced) {
               f.add(s);
            }

            CelestialPhaseClient.setServerNightState(msg.dim, msg.phase, msg.nightIndex, a, f);
      });
      ctx.setPacketHandled(true);
   }
}
