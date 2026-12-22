package com.example.scapeandrunparasites.bestiary.net;

import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.bestiary.cap.BestiaryCapability;
import com.example.scapeandrunparasites.bestiary.cap.IBestiaryProgress;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.Direction;

public class PacketBestiaryRequest {
   private static final boolean DEBUG = false;

   public static void encode(PacketBestiaryRequest msg, PacketBuffer buf) {
   }

   public static PacketBestiaryRequest decode(PacketBuffer buf) {
      PacketBestiaryRequest msg = new PacketBestiaryRequest();
      return msg;
   }

   public static void handle(PacketBestiaryRequest msg, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
            IBestiaryProgress prog = (IBestiaryProgress)mp.getCapability(BestiaryCapability.CAP, (Direction)null);
            if (prog == null) {
               System.out.println("[SRP][BESTIARY] Request: player has NO capability");
            } else {
               BestiaryNetwork.CH.sendTo(new PacketBestiarySync(prog), mp);
            }
      });
      ctx.setPacketHandled(true);
   }
}
