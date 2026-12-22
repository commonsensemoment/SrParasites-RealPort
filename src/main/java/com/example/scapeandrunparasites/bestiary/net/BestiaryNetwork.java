package com.example.scapeandrunparasites.bestiary.net;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.network.simple.SimpleChannel;
import com.example.scapeandrunparasites.network.PacketVengeanceFX;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.network.NetworkRegistry;

public final class BestiaryNetwork {
   public static final String CH_NAME = "srp_bestiary";
   public static final SimpleChannel CH;
   private static int ID;
   private static boolean registered;

   private static int nextId() {
      return ID++;
   }

   private BestiaryNetwork() {
   }

   public static void register() {
      if (!registered) {
         ID = 0;
         CH.registerMessage(nextId(), PacketBestiaryRequest.class, PacketBestiaryRequest::encode, PacketBestiaryRequest::decode, PacketBestiaryRequest::handle);
         CH.registerMessage(nextId(), PacketBestiarySync.class, PacketBestiarySync::encode, PacketBestiarySync::decode, PacketBestiarySync::handle);
         CH.registerMessage(nextId(), PacketVengeanceFX.class, PacketVengeanceFX::encode, PacketVengeanceFX::decode, PacketVengeanceFX::handle);
         CH.registerMessage(nextId(), PacketBestiarySeenCelestial.class, PacketBestiarySeenCelestial::encode, PacketBestiarySeenCelestial::decode, PacketBestiarySeenCelestial::handle);
         System.out.println("[SRP][BESTIARY][NET] Registered packets on channel 'srp_bestiary'");
         registered = true;
      }
   }

   static {
      CH = NetworkRegistry.newSimpleChannel(new ResourceLocation("srparasites", ("srp_bestiary").toLowerCase()), () -> "1", "1"::equals, "1"::equals);
      ID = 0;
      registered = false;
   }
}
