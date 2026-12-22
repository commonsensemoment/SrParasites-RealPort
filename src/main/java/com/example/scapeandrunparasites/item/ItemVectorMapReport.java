package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.client.gui.GuiVectorMapReport;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemVectorMapReport extends Item {
   public static final String NBT_CX = "CenterX";
   public static final String NBT_CZ = "CenterZ";
   public static final String NBT_VX = "VectorX";
   public static final String NBT_VZ = "VectorZ";
   public static final String NBT_R = "Radius";
   public static final String NBT_DAY = "Day";
   public static final String NBT_INDEX = "Index";
   public static final String NBT_TOTAL = "Total";
   public static final String NBT_PRINT_DAY = "PrintDay";
   public static final String NBT_PRINT_TIME = "PrintTime";

   public ItemVectorMapReport(String name) {
      this.setRegistryName("srparasites", name);
      this.stacksTo("srparasites." + name);
      this;
   }

   public ActionResult<ItemStack> use(World worldIn, PlayerEntity playerIn, Hand handIn) {
      ItemStack stack = playerIn.getItemInHand(handIn);
      if (worldIn.isClientSide) {
         this.openGui(stack);
      }

      return new ActionResult(ActionResultType.SUCCESS, stack);
   }

   @OnlyIn(Dist.CLIENT)
   private void openGui(ItemStack stack) {
      Minecraft.getInstance().setScreen(new GuiVectorMapReport(stack));
   }

   @OnlyIn(Dist.CLIENT)
   public void func_150895_a(ItemGroup tab, NonNullList<ItemStack> items) {
      if (this.func_194125_a(tab)) {
         items.add(new ItemStack(this));
      }
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
      tooltip.add(TextFormatting.GRAY + I18n.get("tooltip.srparasites.vector_map", new Object[0]));
      CompoundNBT tag = stack.getTag();
      if (tag != null && tag.contains("PrintDay")) {
         int day = tag.getInt("PrintDay");
         int time = tag.getInt("PrintTime");
         tooltip.add(TextFormatting.DARK_GRAY + I18n.get("tooltip.srparasites.printed", new Object[]{day, time}));
      }

   }

   public static CompoundNBT getOrCreate(ItemStack s) {
      CompoundNBT tag = s.getTag();
      if (tag == null) {
         tag = new CompoundNBT();
         s.setTag(tag);
      }

      return tag;
   }
}
