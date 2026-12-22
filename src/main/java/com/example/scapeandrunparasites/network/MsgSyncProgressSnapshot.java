package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.bestiary.client.gui.CurrentProgressClientCache;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundNBT;

public class MsgSyncProgressSnapshot {
   private CompoundNBT tag;

   public MsgSyncProgressSnapshot() {
      this.tag = new CompoundNBT();
   }

   public MsgSyncProgressSnapshot(SRPProgressSnapshot snapshot) {
      this.tag = snapshot == null ? new CompoundNBT() : snapshot.toNBT();
   }

   public static MsgSyncProgressSnapshot decode(PacketBuffer buf) {
      MsgSyncProgressSnapshot msg = new MsgSyncProgressSnapshot();
      CompoundNBT read = buf.readNbt();
      msg.tag = read == null ? new CompoundNBT() : read;
      return msg;
   }

   public static void encode(MsgSyncProgressSnapshot msg, PacketBuffer buf) {
      buf.writeNbt(msg.tag == null ? new CompoundNBT() : msg.tag);
   }

   public static void handle(MsgSyncProgressSnapshot message, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
               CurrentProgressClientCache.read(message.tag);
      });
      ctx.setPacketHandled(true);
   }
}
