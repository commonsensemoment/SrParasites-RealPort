package com.example.scapeandrunparasites.entity.tile;

import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.container.ContainerInfuserFurnace;
import com.example.scapeandrunparasites.recipes.InfuserFurnaceRecipe;
import com.example.scapeandrunparasites.recipes.InfuserFurnaceRecipes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.tile.ITickableTileEntity;
import net.minecraft.inventory.ItemStackHelper;
import net.minecraft.inventory.container.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.util.Direction;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class TileEntityInfuserFurnace extends TileEntityLockable implements ITickableTileEntity, ISidedInventory {
   public static final int SLOT_SMELT_IN = 0;
   public static final int SLOT_FUEL = 1;
   public static final int SLOT_SMELT_OUT = 2;
   public static final int SLOT_INFUSE_IN = 3;
   public static final int SLOT_INFUSE_OUT = 4;
   public static final int SLOT_BOTTLE_OUT = 5;
   private NonNullList<ItemStack> items;
   private int burnTime;
   private int currentBurnTime;
   private int cookTimeSmelt;
   private int cookTimeInfuse;
   private static final int COOK_TIME_TOTAL = 200;
   private static final int[] TOP = new int[]{0};
   private static final int[] BOTTOM = new int[]{2, 4, 5};
   private static final int[] SIDES = new int[]{1, 3};

   public TileEntityInfuserFurnace() {
      super(SRPBlocks.INFUSER_FURNACE_TILE.get());
      this.items = NonNullList.withSize(6, ItemStack.EMPTY);
   }

   private InfuserFurnaceRecipe getCurrentRecipe() {
      ItemStack smelt = this.getItem(0);
      ItemStack infuse = this.getItem(3);
      return InfuserFurnaceRecipes.find(smelt, infuse);
   }

   public void tick() {
      boolean wasBurning = this.isBurning();
      boolean dirty = false;
      if (this.isBurning()) {
         --this.burnTime;
      }

      InfuserFurnaceRecipe r = this.getCurrentRecipe();
      if (!this.isBurning() && (this.canSmelt() || this.canInfuse(r))) {
         ItemStack fuel = (ItemStack)this.items.get(1);
         int fuelBurn = FurnaceTileEntity.func_145952_a(fuel);
         if (fuelBurn > 0) {
            this.burnTime = fuelBurn;
            this.currentBurnTime = fuelBurn;
            dirty = true;
            Item fuelItem = fuel.getItem();
            fuel.shrink(1);
            if (fuel.isEmpty()) {
               Item container = fuelItem.func_77668_q();
               this.items.set(1, container != null ? new ItemStack(container) : ItemStack.EMPTY);
            }
         }
      }

      if (this.isBurning() && this.canSmelt()) {
         ++this.cookTimeSmelt;
         if (this.cookTimeSmelt >= 200) {
            this.cookTimeSmelt = 0;
            this.doSmelt();
            dirty = true;
         }
      } else {
         this.cookTimeSmelt = 0;
      }

      if (this.isBurning() && this.canInfuse(r)) {
         ++this.cookTimeInfuse;
         if (this.cookTimeInfuse >= (r != null ? r.cookTime : 200)) {
            this.cookTimeInfuse = 0;
            this.doInfuse(r);
            dirty = true;
         }
      } else {
         this.cookTimeInfuse = 0;
      }

      if (wasBurning != this.isBurning()) {
         dirty = true;
      }

      if (dirty) {
         this.setChanged();
      }

   }

   public boolean isBurning() {
      return this.burnTime > 0;
   }

   private boolean canSmelt() {
      ItemStack in = (ItemStack)this.items.get(0);
      if (in.isEmpty()) {
         return false;
      } else {
         ItemStack result = FurnaceRecipes.func_77602_a().func_151395_a(in);
         if (result.isEmpty()) {
            return false;
         } else {
            ItemStack out = (ItemStack)this.items.get(2);
            return this.canOutputStack(out, result);
         }
      }
   }

   private void doSmelt() {
      if (this.canSmelt()) {
         ItemStack in = (ItemStack)this.items.get(0);
         ItemStack result = FurnaceRecipes.func_77602_a().func_151395_a(in).copy();
         ItemStack out = (ItemStack)this.items.get(2);
         this.items.set(2, this.pushToOutput(out, result));
         in.shrink(1);
      }
   }

   private boolean canInfuse(InfuserFurnaceRecipe r) {
      if (r == null) {
         return false;
      } else if (!canMerge(this.getItem(4), r.infusedOut)) {
         return false;
      } else {
         return canMerge(this.getItem(5), r.bottleOut);
      }
   }

   private void doInfuse(InfuserFurnaceRecipe r) {
      if (this.canInfuse(r)) {
         this.getItem(0).shrink(1);
         this.getItem(3).shrink(1);
         this.mergeInto(4, r.infusedOut);
         this.mergeInto(5, r.bottleOut);
         this.setChanged();
      }
   }

   private boolean canOutputStack(ItemStack existing, ItemStack toAdd) {
      if (toAdd.isEmpty()) {
         return false;
      } else if (existing.isEmpty()) {
         return true;
      } else if (!existing.func_77969_a(toAdd)) {
         return false;
      } else {
         int total = existing.getCount() + toAdd.getCount();
         return total <= existing.func_77976_d() && total <= this.getMaxStackSize();
      }
   }

   private ItemStack pushToOutput(ItemStack existing, ItemStack toAdd) {
      if (existing.isEmpty()) {
         return toAdd;
      } else {
         existing.func_190917_f(toAdd.getCount());
         return existing;
      }
   }

   private static boolean canMerge(ItemStack slotStack, ItemStack add) {
      if (add.isEmpty()) {
         return true;
      } else if (slotStack.isEmpty()) {
         return true;
      } else if (!ItemStack.isSame(slotStack, add)) {
         return false;
      } else if (!ItemStack.func_77970_a(slotStack, add)) {
         return false;
      } else {
         return slotStack.getCount() + add.getCount() <= slotStack.func_77976_d();
      }
   }

   private void mergeInto(int slot, ItemStack add) {
      if (!add.isEmpty()) {
         ItemStack cur = this.getItem(slot);
         if (cur.isEmpty()) {
            this.setItem(slot, add.copy());
         } else {
            cur.func_190917_f(add.getCount());
            this.setItem(slot, cur);
         }

      }
   }

   public String func_174875_k() {
      return "srparasites:infuser_furnace";
   }

   public Container func_174876_a(InventoryPlayer playerInventory, PlayerEntity playerIn) {
      return new ContainerInfuserFurnace(playerInventory, this, playerIn);
   }

   public String getString() {
      return "container.infuser_furnace";
   }

   public boolean hasCustomName() {
      return false;
   }

   public ITextComponent getDisplayName() {
      return new TranslationTextComponent(this.getString(), new Object[0]);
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
      return ItemStackHelper.func_188382_a(this.items, index, count);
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

   public boolean func_70300_a(PlayerEntity player) {
      return this.level.getBlockEntity(this.worldPosition) == this && player.distanceToSqr((double)this.worldPosition.getX() + (double)0.5F, (double)this.worldPosition.getY() + (double)0.5F, (double)this.worldPosition.getZ() + (double)0.5F) <= (double)64.0F;
   }

   public void startOpen(PlayerEntity player) {
   }

   public void stopOpen(PlayerEntity player) {
   }

   public boolean canPlaceItem(int index, ItemStack stack) {
      if (index != 2 && index != 4 && index != 5) {
         return index == 1 ? FurnaceTileEntity.func_145954_b(stack) : true;
      } else {
         return false;
      }
   }

   public int getField(int id) {
      switch (id) {
         case 0:
            return this.burnTime;
         case 1:
            return this.currentBurnTime;
         case 2:
            return this.cookTimeSmelt;
         case 3:
            return this.cookTimeInfuse;
         default:
            return 0;
      }
   }

   public void setField(int id, int value) {
      switch (id) {
         case 0:
            this.burnTime = value;
            break;
         case 1:
            this.currentBurnTime = value;
            break;
         case 2:
            this.cookTimeSmelt = value;
            break;
         case 3:
            this.cookTimeInfuse = value;
      }

   }

   public int getFieldCount() {
      return 4;
   }

   public void func_174888_l() {
      this.items.clear();
   }

   public int[] func_180463_a(Direction side) {
      if (side == Direction.DOWN) {
         return BOTTOM;
      } else {
         return side == Direction.UP ? TOP : SIDES;
      }
   }

   public boolean func_180462_a(int index, ItemStack itemStackIn, Direction direction) {
      return this.canPlaceItem(index, itemStackIn);
   }

   public boolean func_180461_b(int index, ItemStack stack, Direction direction) {
      return index == 2 || index == 4 || index == 5;
   }

   public CompoundNBT save(CompoundNBT compound) {
      super.save(compound);
      ListNBT list = new ListNBT();

      for(int i = 0; i < this.items.size(); ++i) {
         ItemStack s = (ItemStack)this.items.get(i);
         if (!s.isEmpty()) {
            CompoundNBT c = new CompoundNBT();
            c.putByte("Slot", (byte)i);
            s.func_77955_b(c);
            list.add(c);
         }
      }

      compound.put("Items", list);
      compound.putInt("BurnTime", this.burnTime);
      compound.putInt("CurrentBurnTime", this.currentBurnTime);
      compound.putInt("CookSmelt", this.cookTimeSmelt);
      compound.putInt("CookInfuse", this.cookTimeInfuse);
      return compound;
   }

   public void load(CompoundNBT compound) {
      super.load(compound);
      this.items = NonNullList.withSize(6, ItemStack.EMPTY);
      ListNBT list = compound.getList("Items", 10);

      for(int i = 0; i < list.size(); ++i) {
         CompoundNBT c = list.getCompound(i);
         int slot = c.getByte("Slot") & 255;
         if (slot >= 0 && slot < this.items.size()) {
            this.items.set(slot, new ItemStack(c));
         }
      }

      this.burnTime = compound.getInt("BurnTime");
      this.currentBurnTime = compound.getInt("CurrentBurnTime");
      this.cookTimeSmelt = compound.getInt("CookSmelt");
      this.cookTimeInfuse = compound.getInt("CookInfuse");
   }
}
