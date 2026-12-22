package com.example.scapeandrunparasites.entity.tile;

import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.container.ContainerParasiteLoot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.NonNullList;

public class TileEntityParasiteLoot extends TileEntityLockable implements IInventory {
   private static final int INV_SIZE = 27;
   private NonNullList<ItemStack> items;

   public TileEntityParasiteLoot() {
      super(SRPBlocks.PARASITE_LOOT_TILE.get());
      this.items = NonNullList.withSize(27, ItemStack.EMPTY);
   }

   public float getFullness() {
      int total = this.getTotalSlots();
      return total <= 0 ? 0.0F : (float)this.getUsedSlotCount() / (float)total;
   }

   public int getFullnessField() {
      return (int)Math.round((double)this.getFullness() * (double)1000.0F);
   }

   public Container func_174876_a(InventoryPlayer playerInventory, PlayerEntity playerIn) {
      return new ContainerParasiteLoot(playerInventory, this, playerIn);
   }

   public String func_174875_k() {
      return "srparasites:parasite_loot";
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
      ItemStack s = ItemStackHelper.func_188382_a(this.items, index, count);
      this.setChanged();
      return s;
   }

   public ItemStack removeItemNoUpdate(int index) {
      ItemStack s = ItemStackHelper.func_188383_a(this.items, index);
      this.setChanged();
      return s;
   }

   public void setItem(int index, ItemStack stack) {
      if (!stack.isEmpty() && !this.canPlaceItem(index, stack)) {
         stack = ItemStack.EMPTY;
      }

      this.items.set(index, stack);
      if (!stack.isEmpty() && stack.getCount() > this.getMaxStackSize()) {
         stack.func_190920_e(this.getMaxStackSize());
      }

      this.setChanged();
   }

   public int getMaxStackSize() {
      return 64;
   }

   public boolean func_70300_a(PlayerEntity player) {
      if (this.level.getBlockEntity(this.worldPosition) != this) {
         return false;
      } else {
         return player.distanceToSqr((double)this.worldPosition.getX() + (double)0.5F, (double)this.worldPosition.getY() + (double)0.5F, (double)this.worldPosition.getZ() + (double)0.5F) <= (double)64.0F;
      }
   }

   public void startOpen(PlayerEntity player) {
   }

   public void stopOpen(PlayerEntity player) {
   }

   public boolean canPlaceItem(int index, ItemStack stack) {
      return isValidParasiteLootItem(stack);
   }

   public static boolean isValidParasiteLootItem(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         if (stack.getItem() instanceof BlockItem) {
            return false;
         } else {
            return stack.getItem().getRegistryName() == null ? false : "srparasites".equals(stack.getItem().getRegistryName().getNamespace());
         }
      } else {
         return false;
      }
   }

   public int getField(int id) {
      return id == 0 ? this.getFullnessField() : 0;
   }

   public void setField(int id, int value) {
   }

   public int getFieldCount() {
      return 1;
   }

   public void func_174888_l() {
      this.items.clear();
   }

   public String getString() {
      return "container.srparasites.parasite_loot";
   }

   public boolean hasCustomName() {
      return false;
   }

   public CompoundNBT save(CompoundNBT tag) {
      super.save(tag);
      ItemStackHelper.saveAllItems(tag, this.items);
      return tag;
   }

   public void load(CompoundNBT tag) {
      super.load(tag);
      this.items = NonNullList.withSize(27, ItemStack.EMPTY);
      ItemStackHelper.loadAllItems(tag, this.items);
   }

   public int getTotalSlots() {
      return this.getContainerSize();
   }

   public int getFreeSlotCount() {
      int free = 0;

      for(int i = 0; i < this.items.size(); ++i) {
         if (((ItemStack)this.items.get(i)).isEmpty()) {
            ++free;
         }
      }

      return free;
   }

   public int getUsedSlotCount() {
      return this.getTotalSlots() - this.getFreeSlotCount();
   }
}
