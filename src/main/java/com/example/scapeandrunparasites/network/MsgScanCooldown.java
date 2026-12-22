package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.gui.ScannerGui;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.BlockPos;

public class MsgScanCooldown {
   private BlockPos pos;
   private int totalTicks;
   private int remainingTicks;
   private boolean started;

   public MsgScanCooldown() {
   }

   public MsgScanCooldown(BlockPos pos, int totalTicks, int remainingTicks, boolean started) {
      this.pos = pos;
      this.totalTicks = totalTicks;
      this.remainingTicks = remainingTicks;
      this.started = started;
   }

   public static void encode(MsgScanCooldown msg, PacketBuffer buf) {
      buf.writeLong(msg.pos.asLong());
      buf.writeInt(msg.totalTicks);
      buf.writeInt(msg.remainingTicks);
      buf.writeBoolean(msg.started);
   }

   public static MsgScanCooldown decode(PacketBuffer buf) {
      MsgScanCooldown msg = new MsgScanCooldown();
      msg.pos = BlockPos.func_177969_a(buf.readLong());
      msg.totalTicks = buf.readInt();
      msg.remainingTicks = buf.readInt();
      msg.started = buf.readBoolean();
      return msg;
   }

   public static void handle(MsgScanCooldown msg, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
            if (Minecraft.getInstance().field_71462_r instanceof ScannerGui) {
               ((ScannerGui)Minecraft.getInstance().field_71462_r).onCooldownUpdate(msg.totalTicks, msg.remainingTicks, msg.started);
            }
      });
      ctx.setPacketHandled(true);
   }
}
