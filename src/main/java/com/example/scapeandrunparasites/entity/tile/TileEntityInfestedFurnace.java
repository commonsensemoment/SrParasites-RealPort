package com.example.scapeandrunparasites.entity.tile;

import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.block.BlockInfestedFurnace;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.tile.ITickableTileEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.Direction;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class TileEntityInfestedFurnace extends TileEntity implements ISidedInventory, ITickableTileEntity, IInteractionObject {
   public static boolean DEBUG = false;
   private static final int[] SLOTS_TOP = new int[]{0};
   private static final int[] SLOTS_BOTTOM = new int[]{2, 1};
   private static final int[] SLOTS_SIDES = new int[]{1};
   private NonNullList<ItemStack> furnaceItemStacks;
   private int furnaceBurnTime;
   private int currentItemBurnTime;
   private int cookTime;
   private int totalCookTime;
   private String customName;

   public TileEntityInfestedFurnace() {
      super(SRPBlocks.INFESTED_FURNACE_TILE.get());
      this.furnaceItemStacks = NonNullList.withSize(3, ItemStack.EMPTY);
      this.totalCookTime = 200;
   }

   public void tick() {
      boolean wasBurning = this.isBurning();
      boolean dirty = false;
      if (this.isBurning()) {
         --this.furnaceBurnTime;
      }

      if (!this.level.isClientSide) {
         ItemStack fuel = (ItemStack)this.furnaceItemStacks.get(1);
         ItemStack input = (ItemStack)this.furnaceItemStacks.get(0);
         if (this.isBurning() || !fuel.isEmpty() && !input.isEmpty()) {
            if (!this.isBurning() && this.canSmelt()) {
               this.furnaceBurnTime = getItemBurnTime(fuel);
               this.currentItemBurnTime = this.furnaceBurnTime;
               if (this.isBurning()) {
                  dirty = true;
                  if (!fuel.isEmpty()) {
                     ItemStack container = fuel.getItem().getContainerItem(fuel);
                     fuel.shrink(1);
                     if (fuel.isEmpty()) {
                        this.furnaceItemStacks.set(1, container);
                     }
                  }
               }
            }

            if (this.isBurning() && this.canSmelt()) {
               ++this.cookTime;
               if (this.cookTime >= this.totalCookTime) {
                  this.cookTime = 0;
                  this.totalCookTime = 200;
                  this.smeltItem();
                  dirty = true;
               }
            } else {
               this.cookTime = 0;
            }
         } else if (!this.isBurning() && this.cookTime > 0) {
            this.cookTime = 0;
         }

         if (wasBurning != this.isBurning()) {
            if (DEBUG) {
               System.out.println("Infested Furnace: burnStateChange pos=" + this.worldPosition + " " + wasBurning + " -> " + this.isBurning());
            }

            BlockInfestedFurnace.setLitState(this.isBurning(), this.level, this.worldPosition);
            dirty = true;
         }
      }

      if (dirty) {
         this.setChanged();
      }

   }

   public boolean isBurning() {
      return this.furnaceBurnTime > 0;
   }

   private boolean canSmelt() {
      ItemStack input = (ItemStack)this.furnaceItemStacks.get(0);
      if (input.isEmpty()) {
         return false;
      } else {
         ItemStack result = FurnaceRecipes.func_77602_a().func_151395_a(input);
         if (result.isEmpty()) {
            return false;
         } else {
            ItemStack output = (ItemStack)this.furnaceItemStacks.get(2);
            if (output.isEmpty()) {
               return true;
            } else if (!output.func_77969_a(result)) {
               return false;
            } else {
               int res = output.getCount() + result.getCount();
               return res <= this.getMaxStackSize() && res <= output.func_77976_d();
            }
         }
      }
   }

   private void smeltItem() {
      if (this.canSmelt()) {
         ItemStack input = (ItemStack)this.furnaceItemStacks.get(0);
         ItemStack result = FurnaceRecipes.func_77602_a().func_151395_a(input);
         ItemStack output = (ItemStack)this.furnaceItemStacks.get(2);
         if (output.isEmpty()) {
            this.furnaceItemStacks.set(2, result.copy());
         } else if (output.getItem() == result.getItem()) {
            output.func_190917_f(result.getCount());
         }

         input.shrink(1);
      }
   }

   public static int getItemBurnTime(ItemStack stack) {
      return FurnaceTileEntity.func_145952_a(stack);
   }

   public int getContainerSize() {
      return this.furnaceItemStacks.size();
   }

   public boolean isEmpty() {
      for(ItemStack itemstack : this.furnaceItemStacks) {
         if (!itemstack.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public ItemStack getItem(int index) {
      return (ItemStack)this.furnaceItemStacks.get(index);
   }

   public ItemStack removeItem(int index, int count) {
      return ItemStackHelper.func_188382_a(this.furnaceItemStacks, index, count);
   }

   public ItemStack removeItemNoUpdate(int index) {
      return ItemStackHelper.func_188383_a(this.furnaceItemStacks, index);
   }

   public void setItem(int index, ItemStack stack) {
      ItemStack prev = (ItemStack)this.furnaceItemStacks.get(index);
      boolean same = !stack.isEmpty() && stack.func_77969_a(prev) && ItemStack.func_77970_a(stack, prev);
      this.furnaceItemStacks.set(index, stack);
      if (stack.getCount() > this.getMaxStackSize()) {
         stack.func_190920_e(this.getMaxStackSize());
      }

      if (index == 0 && !same) {
         this.totalCookTime = 200;
         this.cookTime = 0;
         this.setChanged();
      }

   }

   public String getString() {
      return this.hasCustomName() ? this.customName : "tile.srparasites.infested_furnace.name";
   }

   public boolean hasCustomName() {
      return this.customName != null && !this.customName.isEmpty();
   }

   public void setCustomInventoryName(String name) {
      this.customName = name;
   }

   public ITextComponent getDisplayName() {
      return (ITextComponent)(this.hasCustomName() ? new StringTextComponent(this.customName) : new TranslationTextComponent("tile.srparasites.infested_furnace.name", new Object[0]));
   }

   public int getMaxStackSize() {
      return 64;
   }

   public boolean func_70300_a(PlayerEntity player) {
      TileEntity te = this.level.getBlockEntity(this.worldPosition);
      if (te != this) {
         if (DEBUG) {
            System.out.println("Infested Furnace: isUsableByPlayer FAILED pos=" + this.worldPosition + " worldTE=" + (te == null ? "null" : te.getClass().getName()) + " this=" + this.getClass().getName());
         }

         return false;
      } else {
         return player.distanceToSqr((double)this.worldPosition.getX() + (double)0.5F, (double)this.worldPosition.getY() + (double)0.5F, (double)this.worldPosition.getZ() + (double)0.5F) <= (double)64.0F;
      }
   }

   public void startOpen(PlayerEntity player) {
      if (DEBUG) {
         System.out.println("Infested Furnace: openInventory pos=" + this.worldPosition + " player=" + player.getString());
      }

   }

   public void stopOpen(PlayerEntity player) {
      if (DEBUG) {
         System.out.println("Infested Furnace: closeInventory pos=" + this.worldPosition + " player=" + player.getString());
      }

   }

   public boolean canPlaceItem(int index, ItemStack stack) {
      if (index == 2) {
         return false;
      } else {
         return index != 1 ? true : FurnaceTileEntity.func_145954_b(stack);
      }
   }

   public int[] func_180463_a(Direction side) {
      return side == Direction.DOWN ? SLOTS_BOTTOM : (side == Direction.UP ? SLOTS_TOP : SLOTS_SIDES);
   }

   public boolean func_180462_a(int index, ItemStack itemStackIn, Direction direction) {
      return this.canPlaceItem(index, itemStackIn);
   }

   public boolean func_180461_b(int index, ItemStack stack, Direction direction) {
      if (direction == Direction.DOWN && index == 1) {
         return stack.getItem() == Items.BUCKET;
      } else {
         return true;
      }
   }

   public int getField(int id) {
      switch (id) {
         case 0:
            return this.furnaceBurnTime;
         case 1:
            return this.currentItemBurnTime;
         case 2:
            return this.cookTime;
         case 3:
            return this.totalCookTime;
         default:
            return 0;
      }
   }

   public void setField(int id, int value) {
      switch (id) {
         case 0:
            this.furnaceBurnTime = value;
            break;
         case 1:
            this.currentItemBurnTime = value;
            break;
         case 2:
            this.cookTime = value;
            break;
         case 3:
            this.totalCookTime = value;
      }

   }

   public int getFieldCount() {
      return 4;
   }

   public void func_174888_l() {
      for(int i = 0; i < this.furnaceItemStacks.size(); ++i) {
         this.furnaceItemStacks.set(i, ItemStack.EMPTY);
      }

   }

   public String func_174875_k() {
      return "minecraft:furnace";
   }

   public Container func_174876_a(InventoryPlayer playerInventory, PlayerEntity playerIn) {
      if (DEBUG) {
         System.out.println("Infested Furnace: createContainer pos=" + this.worldPosition + " player=" + playerIn.getString());
      }

      return new ContainerFurnace(playerInventory, this);
   }

   public CompoundNBT save(CompoundNBT compound) {
      super.save(compound);
      ItemStackHelper.saveAllItems(compound, this.furnaceItemStacks);
      compound.putInt("BurnTime", this.furnaceBurnTime);
      compound.putInt("CookTime", this.cookTime);
      compound.putInt("CookTimeTotal", this.totalCookTime);
      compound.putInt("CurrentBurnTime", this.currentItemBurnTime);
      if (this.hasCustomName()) {
         compound.putString("CustomName", this.customName);
      }

      return compound;
   }

   public void load(CompoundNBT compound) {
      super.load(compound);
      this.furnaceItemStacks = NonNullList.withSize(3, ItemStack.EMPTY);
      ItemStackHelper.loadAllItems(compound, this.furnaceItemStacks);
      this.furnaceBurnTime = compound.getInt("BurnTime");
      this.cookTime = compound.getInt("CookTime");
      this.totalCookTime = compound.getInt("CookTimeTotal");
      this.currentItemBurnTime = compound.getInt("CurrentBurnTime");
      if (compound.contains("CustomName", 8)) {
         this.customName = compound.getString("CustomName");
      }

   }
}
