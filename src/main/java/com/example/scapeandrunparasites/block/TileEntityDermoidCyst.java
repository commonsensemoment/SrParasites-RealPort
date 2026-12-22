package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPSounds;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.tile.ITickableTileEntity;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.inventory.container.ChestContainer;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;

public class TileEntityDermoidCyst extends TileEntityLockableLoot implements ITickableTileEntity {
   private NonNullList<ItemStack> items;
   private String customName;
   private int numPlayersUsing;
   private int ticksSinceSync;

   public TileEntityDermoidCyst() {
      super(SRPBlocks.DERMOID_CYST_TILE.get());
      this.items = NonNullList.withSize(27, ItemStack.EMPTY);
      this.numPlayersUsing = 0;
      this.ticksSinceSync = 0;
   }

   protected NonNullList<ItemStack> func_190576_q() {
      return this.items;
   }

   public int getContainerSize() {
      return this.items.size();
   }

   public boolean isEmpty() {
      for(ItemStack s : this.items) {
         if (!s.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public ItemStack getItem(int index) {
      return (ItemStack)this.items.get(index);
   }

   public ItemStack removeItem(int index, int count) {
      ItemStack stack = ItemStackHelper.func_188382_a(this.items, index, count);
      if (!stack.isEmpty()) {
         this.setChanged();
      }

      return stack;
   }

   public ItemStack removeItemNoUpdate(int index) {
      return ItemStackHelper.func_188383_a(this.items, index);
   }

   public void setItem(int index, ItemStack stack) {
      this.items.set(index, stack);
      if (!stack.isEmpty() && stack.getCount() > this.getMaxStackSize()) {
         stack.func_190920_e(this.getMaxStackSize());
      }

      this.setChanged();
   }

   public int getMaxStackSize() {
      return 64;
   }

   public String getString() {
      return this.hasCustomName() ? this.customName : "container.dermoid_cyst";
   }

   public boolean hasCustomName() {
      return this.customName != null && !this.customName.isEmpty();
   }

   public void func_190575_a(String name) {
      this.customName = name;
      this.markForRenderUpdate();
   }

   public String func_174875_k() {
      return "minecraft:chest";
   }

   public Container func_174876_a(InventoryPlayer inv, PlayerEntity player) {
      return new ChestContainer(inv, this, player);
   }

   public boolean isNamedBoris() {
      if (this.customName == null) {
         return false;
      } else {
         String n = this.customName.trim();
         return "Boris".equalsIgnoreCase(n) || "Borris".equalsIgnoreCase(n);
      }
   }

   public int getNumPlayersUsing() {
      return this.numPlayersUsing;
   }

   public void startOpen(PlayerEntity player) {
      if (!player.isSpectator()) {
         ++this.numPlayersUsing;
         if (!this.level.isClientSide) {
            this.level.playSound((PlayerEntity)null, this.worldPosition, SRPSounds.FLESH_GROW.get(), SoundCategory.BLOCKS, 10.0F, 1.0F);
            this.level.blockEvent(this.worldPosition, this.getBlockState(), 1, this.numPlayersUsing);
         }

         this.markForRenderUpdate();
      }
   }

   public void stopOpen(PlayerEntity player) {
      if (!player.isSpectator()) {
         this.numPlayersUsing = Math.max(0, this.numPlayersUsing - 1);
         if (!this.level.isClientSide) {
            this.level.playSound((PlayerEntity)null, this.worldPosition, SRPSounds.FLESH_GROW.get(), SoundCategory.BLOCKS, 10.0F, 1.0F);
            this.level.blockEvent(this.worldPosition, this.getBlockState(), 1, this.numPlayersUsing);
         }

         this.markForRenderUpdate();
      }
   }

   public boolean triggerEvent(int id, int param) {
      if (id == 1) {
         this.numPlayersUsing = param;
         if (this.level != null) {
            this.level.func_175704_b(this.worldPosition, this.worldPosition);
         }

         return true;
      } else {
         return super.triggerEvent(id, param);
      }
   }

   public void tick() {
      if (this.level != null && !this.level.isClientSide) {
         if (++this.ticksSinceSync % 80 == 0) {
            int old = this.numPlayersUsing;
            this.numPlayersUsing = 0;
            double r = (double)5.0F;
            AxisAlignedBB box = (new AxisAlignedBB(this.worldPosition)).inflate(r);

            for(PlayerEntity p : this.level.getEntitiesOfClass(PlayerEntity.class, box)) {
               if (p.containerMenu instanceof ChestContainer) {
                  IInventory lower = ((ChestContainer)p.containerMenu).getContainer();
                  if (lower == this) {
                     ++this.numPlayersUsing;
                  }
               }
            }

            if (this.numPlayersUsing != old) {
               this.level.blockEvent(this.worldPosition, this.getBlockState(), 1, this.numPlayersUsing);
               this.level.func_175704_b(this.worldPosition, this.worldPosition);
            }
         }

      }
   }

   public void load(CompoundNBT nbt) {
      super.load(nbt);
      this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
      if (!this.tryLoadLootTable(nbt)) {
         ItemStackHelper.loadAllItems(nbt, this.items);
      }

      if (nbt.contains("CustomName", 8)) {
         this.customName = nbt.getString("CustomName");
      }

   }

   public CompoundNBT save(CompoundNBT nbt) {
      super.save(nbt);
      if (!this.trySaveLootTable(nbt)) {
         ItemStackHelper.saveAllItems(nbt, this.items);
      }

      if (this.hasCustomName()) {
         nbt.putString("CustomName", this.customName);
      }

      return nbt;
   }

   private void markForRenderUpdate() {
      if (this.level != null) {
         this.level.func_175704_b(this.worldPosition, this.worldPosition);
         if (!this.level.isClientSide) {
            this.level.updateNeighborsAt(this.worldPosition, this.getBlockState(), false);
         }
      }

      this.setChanged();
   }
}
