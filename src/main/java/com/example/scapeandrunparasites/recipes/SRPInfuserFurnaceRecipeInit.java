package com.example.scapeandrunparasites.recipes;

import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.Ingredient;

public final class SRPInfuserFurnaceRecipeInit {
   private SRPInfuserFurnaceRecipeInit() {
   }

   private static void addGlassSwap(ItemStack y16, ItemStack x32) {
      InfuserFurnaceRecipes.add(new InfuserFurnaceRecipe(Ingredient.of(new ItemStack[]{new ItemStack(SRPBlocks.InfestedGlass.get(), 32)}), Ingredient.of(new ItemStack[]{y16}), x32, ItemStack.EMPTY, 200));
   }

   public static void init() {
      InfuserFurnaceRecipes.add(new InfuserFurnaceRecipe(Ingredient.of(new ItemStack[]{new ItemStack(Items.IRON_INGOT)}), Ingredient.of(new ItemStack[]{new ItemStack(SRPItems.DEADBLOOD_FLUID.get())}), new ItemStack(SRPItems.semiorganicingot.get(), 1), new ItemStack(Items.GLASS_BOTTLE, 1), 200));
      InfuserFurnaceRecipes.add(new InfuserFurnaceRecipe(Ingredient.of(new ItemStack[]{new ItemStack(SRPBlocks.InfestedSand.get())}), Ingredient.of(new ItemStack[]{new ItemStack(SRPItems.DEADBLOOD_FLUID.get())}), new ItemStack(SRPBlocks.InfestedGlass.get(), 1), new ItemStack(Items.GLASS_BOTTLE, 1), 200));
      addGlassSwap(new ItemStack(SRPBlocks.CookedFlesh.get(), 16), new ItemStack(SRPBlocks.BloodyGlass.get(), 2));
      addGlassSwap(new ItemStack(SRPBlocks.InfestedTerracotta.get(), 16), new ItemStack(SRPBlocks.AshenGlass.get(), 2));
      addGlassSwap(new ItemStack(SRPBlocks.PolandSkinBlock.get(), 16), new ItemStack(SRPBlocks.SepiaGlass.get(), 2));
      addGlassSwap(new ItemStack(SRPBlocks.HarleskinnBlock.get(), 16), new ItemStack(SRPBlocks.HarlequinnGlass.get(), 2));
      addGlassSwap(new ItemStack(Blocks.ICE, 16), new ItemStack(SRPBlocks.ShroudedGlass.get(), 2));
      addGlassSwap(new ItemStack(SRPBlocks.ResidueBlock.get(), 16), new ItemStack(SRPBlocks.MoodyGlass.get(), 2));
      addGlassSwap(new ItemStack(SRPBlocks.gothShroom.get(), 16), new ItemStack(SRPBlocks.ShadeGlass.get(), 2));
   }
}
