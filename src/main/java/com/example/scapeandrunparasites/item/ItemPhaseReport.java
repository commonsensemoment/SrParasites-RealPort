package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.bestiary.client.gui.GuiPhaseReport;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemPhaseReport extends ItemBase {
   public static final String NBT_PRINT_DAY = "PrintDay";
   public static final String NBT_PRINT_TIME = "PrintTime";
   public static final String NBT_DIMENSION = "PhaseDimension";
   public static final String NBT_PHASE = "PhaseValue";
   public static final String NBT_TOTAL_POINTS = "PhaseTotalPoints";
   public static final String NBT_POINTS_NEXT = "PhasePointsNext";
   public static final String NBT_PROGRESS = "PhaseProgress";
   public static final String NBT_COOLDOWN = "PhaseCooldown";
   public static final String NBT_CAN_GAIN = "PhaseCanGain";
   public static final String NBT_CAN_LOSS = "PhaseCanLoss";
   public static final String NBT_MOBCAP = "PhaseMobcap";
   public static final String NBT_GENERATION = "PhaseGeneration";
   public static final String NBT_GEN_TICKS = "PhaseGenTicks";
   public static final String NBT_PARASITE_COUNT = "PhaseParasiteCount";
   public static final String NBT_COTH_COUNT = "PhaseCothCount";
   public static final String NBT_TOTAL_MOBS = "PhaseTotalMobs";

   public ItemPhaseReport(String name, int maxStack, byte id) {
      super(name, maxStack, id);
   }

   public static CompoundNBT getOrCreate(ItemStack stack) {
      CompoundNBT tag = stack.getTag();
      if (tag == null) {
         tag = new CompoundNBT();
         stack.setTag(tag);
      }

      return tag;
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
      Minecraft.getInstance().setScreen(new GuiPhaseReport(stack));
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
      if (tooltip != null) {
         tooltip.add(TextFormatting.GRAY + I18n.get("tooltip.srparasites.phase_report", new Object[0]));
         CompoundNBT tag = stack.getTag();
         if (tag != null && tag.contains("PrintDay")) {
            int day = tag.getInt("PrintDay");
            int time = tag.getInt("PrintTime");
            tooltip.add(TextFormatting.DARK_GRAY + I18n.get("tooltip.srparasites.printed", new Object[]{day, time}));
         }

      }
   }

   public String func_77653_i(ItemStack stack) {
      return new net.minecraft.util.text.TranslationTextComponent("item.srparasites.phase_report.name").getString();
   }
}
