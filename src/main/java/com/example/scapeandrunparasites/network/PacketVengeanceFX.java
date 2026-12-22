package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.client.fx.ParticleVengeance;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.vector.Vector3d;

public class PacketVengeanceFX {
   public static final byte SPARKS = 0;
   public static final byte IMPACT_DUST = 1;
   public static final byte HEAVY_BLEED = 2;
   public static final byte LIGHTNING_EXPL = 3;
   private byte type;
   private double x;
   private double y;
   private double z;
   private float a;
   private int count;

   public PacketVengeanceFX() {
   }

   public PacketVengeanceFX(byte type, Vector3d pos, float a, int count) {
      this.type = type;
      this.x = pos.x;
      this.y = pos.y;
      this.z = pos.z;
      this.a = a;
      this.count = count;
   }

   public static void encode(PacketVengeanceFX msg, PacketBuffer buf) {
      buf.writeByte(msg.type);
      buf.writeDouble(msg.x);
      buf.writeDouble(msg.y);
      buf.writeDouble(msg.z);
      buf.writeFloat(msg.a);
      buf.writeInt(msg.count);
   }

   public static PacketVengeanceFX decode(PacketBuffer buf) {
      PacketVengeanceFX msg = new PacketVengeanceFX();
      msg.type = buf.readByte();
      msg.x = buf.readDouble();
      msg.y = buf.readDouble();
      msg.z = buf.readDouble();
      msg.a = buf.readFloat();
      msg.count = buf.readInt();
      return msg;
   }

   public static void handle(PacketVengeanceFX msg, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
               Vector3d pos = new Vector3d(msg.x, msg.y, msg.z);
               switch (msg.type) {
                  case 0:
                     ParticleVengeance.electricSparksAround(pos, msg.a, msg.count);
                     break;
                  case 1:
                     ParticleVengeance.impactDust(pos, msg.count);
                     break;
                  case 2:
                     ParticleVengeance.heavyBleedAround(pos, msg.count);
                     break;
                  case 3:
                     ParticleVengeance.lightningExplosion(pos);
               }
      });
      ctx.setPacketHandled(true);
   }
}
