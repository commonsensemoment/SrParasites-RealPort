package com.example.scapeandrunparasites.entity.tile;

import com.example.scapeandrunparasites.init.SRPBlocks;
import javax.annotation.Nullable;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.math.BlockPos;

public class TileEntityNodeRelay extends TileEntity {
   public TileEntityNodeRelay() {
      super(SRPBlocks.NODE_RELAY_TILE.get());
   }

   @Nullable
   private BlockPos controllerPos;

   public void setControllerPos(@Nullable BlockPos pos) {
      this.controllerPos = pos;
      this.setChanged();
      if (this.level != null && !this.level.isClientSide) {
         this.level.sendBlockUpdated(pos == null ? this.getBlockPos() : this.getBlockPos(), this.level.getBlockState(this.getBlockPos()), this.level.getBlockState(this.getBlockPos()), 3);
      }

   }

   @Nullable
   public BlockPos getControllerPos() {
      return this.controllerPos;
   }

   public CompoundNBT save(CompoundNBT nbt) {
      super.save(nbt);
      if (this.controllerPos != null) {
         nbt.put("ControllerPos", NBTUtil.func_186859_a(this.controllerPos));
      }

      return nbt;
   }

   public void load(CompoundNBT nbt) {
      super.load(nbt);
      if (nbt.contains("ControllerPos", 10)) {
         this.controllerPos = NBTUtil.func_186861_c(nbt.getCompound("ControllerPos"));
      } else {
         this.controllerPos = null;
      }

   }

   public CompoundNBT func_189517_E_() {
      return this.save(new CompoundNBT());
   }

   public SPacketUpdateTileEntity func_189518_D_() {
      return new SPacketUpdateTileEntity(this.getBlockPos(), 0, this.func_189517_E_());
   }

   public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
      this.load(pkt.func_148857_g());
   }
}
