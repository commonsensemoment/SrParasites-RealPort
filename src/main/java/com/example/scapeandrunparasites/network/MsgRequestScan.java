package com.example.scapeandrunparasites.network;

import net.minecraftforge.fml.network.PacketDistributor;
import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.entity.tile.TileEntityRelayController;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;

public class MsgRequestScan {
   private BlockPos pos;

   public MsgRequestScan() {
   }

   public MsgRequestScan(BlockPos pos) {
      this.pos = pos;
   }

   public static void encode(MsgRequestScan msg, PacketBuffer buf) {
      buf.writeLong(msg.pos.asLong());
   }

   public static MsgRequestScan decode(PacketBuffer buf) {
      MsgRequestScan msg = new MsgRequestScan();
      msg.pos = BlockPos.func_177969_a(buf.readLong());
      return msg;
   }

   public static void handle(MsgRequestScan msg, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
            TileEntity te = world.getBlockEntity(msg.pos);
            if (te instanceof TileEntityRelayController) {
               TileEntityRelayController rc = (TileEntityRelayController)te;
               boolean started = false;
               if (rc.canScan()) {
                  boolean ok = rc.performScan(player);
                  if (ok) {
                     rc.startCooldown();
                     started = true;
                  }
               }

               int remaining = rc.getCooldownRemainingTicks();
               int total = rc.getCooldownTotalTicks();
               SRPNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity)player), new MsgScanCooldown(msg.pos, total, remaining, started));
            }
      });
      ctx.setPacketHandled(true);
   }
}
