package com.example.scapeandrunparasites.compatibility.jei;

import javax.annotation.Nonnull;
import net.minecraft.util.ResourceLocation;

public class SRPBrewingCategory implements IRecipeCategory<SRPBrewingJEIRecipe> {
   public static final String UID = "srparasites.srp_brewing";
   private static final ResourceLocation VANILLA_BREWING = new ResourceLocation("minecraft", "textures/gui/container/brewing_stand.png");
   private final IDrawable background;

   public SRPBrewingCategory(IGuiHelper guiHelper) {
      this.background = guiHelper.createDrawable(VANILLA_BREWING, 0, 0, 176, 80);
   }

   @Nonnull
   public String getUid() {
      return "srparasites.srp_brewing";
   }

   @Nonnull
   public String getTitle() {
      return "SRP Brewing";
   }

   @Nonnull
   public String getModName() {
      return "Scape and Run: Parasites";
   }

   @Nonnull
   public IDrawable getBackground() {
      return this.background;
   }

   public void setRecipe(@Nonnull IRecipeLayout recipeLayout, @Nonnull SRPBrewingJEIRecipe recipeWrapper, @Nonnull IIngredients ingredients) {
      IGuiItemStackGroup stacks = recipeLayout.getItemStacks();
      stacks.init(0, true, 55, 50);
      stacks.init(1, true, 78, 16);
      stacks.init(2, false, 101, 50);
      stacks.set(ingredients);
   }
}
