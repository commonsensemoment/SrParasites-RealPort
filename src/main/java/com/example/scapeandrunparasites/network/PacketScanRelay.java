package com.example.scapeandrunparasites.network;

import java.util.function.Supplier;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraft.network.PacketBuffer;
import com.example.scapeandrunparasites.entity.tile.TileEntityRelayController;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.api.distmarker.Dist;

public class PacketScanRelay {
   private int x;
   private int y;
   private int z;

   public PacketScanRelay() {
   }

   public PacketScanRelay(BlockPos pos) {
      this.x = pos.getX();
      this.y = pos.getY();
      this.z = pos.getZ();
   }

   public BlockPos getPos() {
      return new BlockPos(this.x, this.y, this.z);
   }

   public static void encode(PacketScanRelay msg, PacketBuffer buf) {
      buf.writeInt(msg.x);
      buf.writeInt(msg.y);
      buf.writeInt(msg.z);
   }

   public static PacketScanRelay decode(PacketBuffer buf) {
      PacketScanRelay msg = new PacketScanRelay();
      msg.x = buf.readInt();
      msg.y = buf.readInt();
      msg.z = buf.readInt();
      return msg;
   }

   public static void handle(PacketScanRelay msg, Supplier<NetworkEvent.Context> contextSupplier) {
      NetworkEvent.Context ctx = contextSupplier.get();
      ctx.enqueueWork(() -> {
               TileEntity te = player.level.getBlockEntity(msg.getPos());
               if (te instanceof TileEntityRelayController) {
                  ((TileEntityRelayController)te).performScan(player);
               }
      });
      ctx.setPacketHandled(true);
   }
}
