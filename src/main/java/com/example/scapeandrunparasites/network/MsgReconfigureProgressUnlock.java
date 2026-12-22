package com.example.scapeandrunparasites.network;

import net.minecraftforge.fml.network.PacketDistributor;
import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.bestiary.cap.BestiaryCapability;
import com.example.scapeandrunparasites.bestiary.cap.IBestiaryProgress;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;

public class MsgReconfigureProgressUnlock {
   private boolean unlockPhase;
   private boolean unlockUD;

   public MsgReconfigureProgressUnlock() {
   }

   public MsgReconfigureProgressUnlock(boolean unlockPhase, boolean unlockUD) {
      this.unlockPhase = unlockPhase;
      this.unlockUD = unlockUD;
   }

   public static MsgReconfigureProgressUnlock decode(PacketBuffer buf) {
      MsgReconfigureProgressUnlock msg = new MsgReconfigureProgressUnlock();
      msg.unlockPhase = buf.readBoolean();
      msg.unlockUD = buf.readBoolean();
      return msg;
   }

   public static void encode(MsgReconfigureProgressUnlock msg, PacketBuffer buf) {
      buf.writeBoolean(msg.unlockPhase);
      buf.writeBoolean(msg.unlockUD);
   }

   public static void handle(MsgReconfigureProgressUnlock message, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
               IBestiaryProgress prog = (IBestiaryProgress)player.getCapability(BestiaryCapability.CAP, (Direction)null);
               if (prog != null) {
                  boolean changed = false;
                  if (message.unlockPhase && !prog.hasUnlockedProgressPhase() && MsgReconfigureProgressUnlock.Handler.consumeOne(player, "srparasites:evclock")) {
                     prog.setUnlockedProgressPhase(true);
                     changed = true;
                  }

                  if (message.unlockUD && !prog.hasUnlockedProgressUD() && MsgReconfigureProgressUnlock.Handler.consumeOne(player, "srparasites:levelclock")) {
                     prog.setUnlockedProgressUD(true);
                     changed = true;
                  }

                  SRPProgressSnapshot snapshot = SRPProgressSnapshot.collect(player.level, player);
                  SRPNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity)player), new MsgSyncProgressSnapshot(snapshot));
               }
      });
      ctx.setPacketHandled(true);
   }
}
