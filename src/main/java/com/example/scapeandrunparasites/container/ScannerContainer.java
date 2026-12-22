package com.example.scapeandrunparasites.container;

import com.example.scapeandrunparasites.entity.tile.TileEntityRelayController;
import com.example.scapeandrunparasites.item.ItemModule;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

public class ScannerContainer extends Container {
   private final TileEntityRelayController te;
   private final boolean clientFallback;

   public ScannerContainer(InventoryPlayer playerInv, TileEntityRelayController te) {
      this.te = te;
      IItemHandler handler = (IItemHandler)te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, (Direction)null);
      boolean fallback = handler == null;
      this.clientFallback = fallback;
      if (fallback) {
         handler = new ReadonlyClientHandler();
      }

      this.addSlot(new SlotItemHandler(handler, 0, 80, 35) {
         public boolean func_75214_a(ItemStack stack) {
            if (ScannerContainer.this.clientFallback) {
               return false;
            } else {
               return stack != null && !stack.isEmpty() && stack.getItem() instanceof ItemModule;
            }
         }

         public int func_75219_a() {
            return 1;
         }

         public boolean func_82869_a(PlayerEntity playerIn) {
            return !ScannerContainer.this.clientFallback && super.func_82869_a(playerIn);
         }
      });
      int xStart = 8;
      int yStart = 84;

      for(int row = 0; row < 3; ++row) {
         for(int col = 0; col < 9; ++col) {
            this.addSlot(new Slot(playerInv, col + row * 9 + 9, xStart + col * 18, yStart + row * 18));
         }
      }

      for(int i = 0; i < 9; ++i) {
         this.addSlot(new Slot(playerInv, i, xStart + i * 18, yStart + 58));
      }

   }

   public boolean func_75145_c(PlayerEntity playerIn) {
      if (this.te.func_145831_w() != null && this.te.func_145831_w().getBlockEntity(this.te.getBlockPos()) == this.te) {
         double cx = (double)this.te.getBlockPos().getX() + (double)0.5F;
         double cy = (double)this.te.getBlockPos().getY() + (double)0.5F;
         double cz = (double)this.te.getBlockPos().getZ() + (double)0.5F;
         return playerIn.distanceToSqr(cx, cy, cz) <= (double)64.0F;
      } else {
         return false;
      }
   }

   public ItemStack func_82846_b(PlayerEntity playerIn, int index) {
      if (this.clientFallback) {
         return ItemStack.EMPTY;
      } else {
         ItemStack ret = ItemStack.EMPTY;
         Slot slot = (Slot)this.field_75151_b.get(index);
         if (slot != null && slot.func_75216_d()) {
            ItemStack in = slot.func_75211_c();
            ret = in.copy();
            if (index == 0) {
               if (!this.moveItemStackTo(in, 1, this.field_75151_b.size(), true)) {
                  return ItemStack.EMPTY;
               }
            } else {
               if (!(in.getItem() instanceof ItemModule)) {
                  return ItemStack.EMPTY;
               }

               if (!this.moveItemStackTo(in, 0, 1, false)) {
                  return ItemStack.EMPTY;
               }
            }

            if (in.isEmpty()) {
               slot.func_75215_d(ItemStack.EMPTY);
            } else {
               slot.func_75218_e();
            }
         }

         return ret;
      }
   }

   private static final class ReadonlyClientHandler implements IItemHandlerModifiable {
      private final ItemStack[] slots;

      private ReadonlyClientHandler() {
         this.slots = new ItemStack[]{ItemStack.EMPTY};
      }

      public int getSlots() {
         return 1;
      }

      public ItemStack getStackInSlot(int slot) {
         return this.slots[0];
      }

      public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
         return stack;
      }

      public ItemStack extractItem(int slot, int amount, boolean simulate) {
         return ItemStack.EMPTY;
      }

      public int getSlotLimit(int slot) {
         return 1;
      }

      public boolean isItemValid(int slot, ItemStack stack) {
         return stack != null && !stack.isEmpty() && stack.getItem() instanceof ItemModule;
      }

      public void setStackInSlot(int slot, ItemStack stack) {
         this.slots[0] = stack;
      }
   }
}
