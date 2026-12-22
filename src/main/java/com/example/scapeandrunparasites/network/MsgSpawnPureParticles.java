package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.client.particle.SRPParticleRegistry;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;

public class MsgSpawnPureParticles {
   public double x;
   public double y;
   public double z;
   public int count;
   public int kind;

   public MsgSpawnPureParticles() {
   }

   public MsgSpawnPureParticles(double x, double y, double z, int count, int kind) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.count = count;
      this.kind = kind;
   }

   public static MsgSpawnPureParticles decode(PacketBuffer buf) {
      MsgSpawnPureParticles msg = new MsgSpawnPureParticles();
      msg.x = buf.readDouble();
      msg.y = buf.readDouble();
      msg.z = buf.readDouble();
      msg.count = buf.readInt();
      msg.kind = buf.readInt();
      return msg;
   }

   public static void encode(MsgSpawnPureParticles msg, PacketBuffer buf) {
      buf.writeDouble(msg.x);
      buf.writeDouble(msg.y);
      buf.writeDouble(msg.z);
      buf.writeInt(msg.count);
      buf.writeInt(msg.kind);
   }

   public static void handle(MsgSpawnPureParticles msg, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
         if (ctx.side == Dist.CLIENT) {
            MsgSpawnPureParticles.ClientHandler.handleClient(msg);
         }
      });
      ctx.setPacketHandled(true);
   }

   private static class ClientHandler {
      public static void handleClient(MsgSpawnPureParticles msg) {
         Minecraft.getInstance().enqueueWork(() -> {
            if (Minecraft.getInstance().level != null) {
               SRPParticleRegistry.spawnPureBurst(Minecraft.getInstance().level, msg.x, msg.y, msg.z, msg.count, msg.kind);
            }
         });
      }
   }
}
