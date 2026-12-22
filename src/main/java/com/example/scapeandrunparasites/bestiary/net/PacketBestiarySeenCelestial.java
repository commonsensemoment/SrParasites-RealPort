package com.example.scapeandrunparasites.bestiary.net;

import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.bestiary.cap.BestiaryCapability;
import com.example.scapeandrunparasites.bestiary.cap.IBestiaryProgress;
import com.example.scapeandrunparasites.client.celestial.CelestialObjectRegistry;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;

public class PacketBestiarySeenCelestial {
   private String id;

   public PacketBestiarySeenCelestial() {
   }

   public PacketBestiarySeenCelestial(String id) {
      this.id = id;
   }

   public static void encode(PacketBestiarySeenCelestial msg, PacketBuffer buf) {
      buf.writeUtf(msg.id == null ? "" : msg.id);
   }

   public static PacketBestiarySeenCelestial decode(PacketBuffer buf) {
      PacketBestiarySeenCelestial msg = new PacketBestiarySeenCelestial();
      msg.id = buf.readUtf(32767);
      if (msg.id != null && msg.id.isEmpty()) {
         msg.id = null;
      }

      return msg;
   }

   private static void grantAdvancement(ServerPlayerEntity mp, String advancementPath) {
      if (mp != null && mp.field_71133_b != null) {
         Advancement adv = mp.field_71133_b.getAdvancements().getAdvancement(new ResourceLocation("srparasites", advancementPath));
         if (adv != null) {
            PlayerAdvancements pa = mp.getAdvancements();
            AdvancementProgress progress = pa.getOrStartProgress(adv);

            for(String criterion : progress.func_192107_d()) {
               pa.award(adv, criterion);
            }

         }
      }
   }

   private static void checkCelestialDiscoveryAdvancements(ServerPlayerEntity mp, IBestiaryProgress prog) {
      if (mp != null && prog != null) {
         int total = CelestialObjectRegistry.getObjectCount();
         if (total > 0) {
            int discovered = prog.getSeenCelestials().size();
            int halfThreshold = CelestialObjectRegistry.getHalfDiscoveryThreshold();
            if (discovered >= halfThreshold) {
               grantAdvancement(mp, "columbus");
            }

            if (discovered >= total) {
               grantAdvancement(mp, "stolas");
            }

         }
      }
   }

   public static void handle(PacketBestiarySeenCelestial msg, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
               IBestiaryProgress prog = (IBestiaryProgress)mp.getCapability(BestiaryCapability.CAP, (Direction)null);
               if (prog != null) {
                  if (!prog.hasSeenCelestial(msg.id)) {
                     prog.markCelestialSeen(msg.id);
                  }

                  PacketBestiarySeenCelestial.checkCelestialDiscoveryAdvancements(mp, prog);
                  BestiaryNetwork.CH.sendTo(new PacketBestiarySync(prog), mp);
               }
      });
      ctx.setPacketHandled(true);
   }
}
