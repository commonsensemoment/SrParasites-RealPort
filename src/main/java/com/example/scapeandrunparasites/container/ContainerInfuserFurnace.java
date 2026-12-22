package com.example.scapeandrunparasites.container;

import com.example.scapeandrunparasites.entity.tile.TileEntityInfuserFurnace;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.ItemStack;

public class ContainerInfuserFurnace extends Container {
   private final TileEntityInfuserFurnace te;
   private int burnTime;
   private int currentBurnTime;
   private int cookSmelt;
   private int cookInfuse;

   public ContainerInfuserFurnace(InventoryPlayer playerInv, TileEntityInfuserFurnace te, PlayerEntity player) {
      this.te = te;
      this.addSlot(new Slot(te, 0, 56, 17));
      this.addSlot(new Slot(te, 1, 56, 53) {
         public boolean func_75214_a(ItemStack stack) {
            return FurnaceTileEntity.func_145954_b(stack);
         }
      });
      this.addSlot(new Slot(te, 3, 30, 35));
      this.addSlot(new SlotFurnaceOutput(player, te, 4, 140, 53));
      this.addSlot(new SlotFurnaceOutput(player, te, 5, 116, 35));
      this.addSlot(new SlotFurnaceOutput(player, te, 2, 140, 17));

      for(int row = 0; row < 3; ++row) {
         for(int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
         }
      }

      for(int col = 0; col < 9; ++col) {
         this.addSlot(new Slot(playerInv, col, 8 + col * 18, 142));
      }

   }

   public void func_75132_a(IContainerListener listener) {
      super.func_75132_a(listener);
      listener.func_175173_a(this, this.te);
   }

   public void func_75142_b() {
      super.func_75142_b();

      for(IContainerListener l : this.field_75149_d) {
         if (this.burnTime != this.te.getField(0)) {
            l.setContainerData(this, 0, this.te.getField(0));
         }

         if (this.currentBurnTime != this.te.getField(1)) {
            l.setContainerData(this, 1, this.te.getField(1));
         }

         if (this.cookSmelt != this.te.getField(2)) {
            l.setContainerData(this, 2, this.te.getField(2));
         }

         if (this.cookInfuse != this.te.getField(3)) {
            l.setContainerData(this, 3, this.te.getField(3));
         }
      }

      this.burnTime = this.te.getField(0);
      this.currentBurnTime = this.te.getField(1);
      this.cookSmelt = this.te.getField(2);
      this.cookInfuse = this.te.getField(3);
   }

   public void func_75137_b(int id, int data) {
      this.te.setField(id, data);
   }

   public boolean func_75145_c(PlayerEntity playerIn) {
      return this.te.func_70300_a(playerIn);
   }

   public ItemStack func_82846_b(PlayerEntity playerIn, int index) {
      ItemStack empty = ItemStack.EMPTY;
      Slot slot = (Slot)this.field_75151_b.get(index);
      if (slot != null && slot.func_75216_d()) {
         ItemStack stack = slot.func_75211_c();
         ItemStack copy = stack.copy();
         int TE_SLOTS = 6;
         int INV_START = 6;
         int INV_END = this.field_75151_b.size();
         if (index < 6) {
            if (!this.moveItemStackTo(stack, 6, INV_END, true)) {
               return empty;
            }
         } else if (FurnaceTileEntity.func_145954_b(stack)) {
            if (!this.moveItemStackTo(stack, 1, 2, false)) {
               return empty;
            }
         } else if (!this.moveItemStackTo(stack, 0, 1, false) && !this.moveItemStackTo(stack, 3, 4, false)) {
            return empty;
         }

         if (stack.isEmpty()) {
            slot.func_75215_d(ItemStack.EMPTY);
         } else {
            slot.func_75218_e();
         }

         return copy;
      } else {
         return empty;
      }
   }
}
