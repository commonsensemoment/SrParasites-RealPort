package com.example.scapeandrunparasites.item;

import java.util.List;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemAlveoli extends ItemBase {
   private static final int DURATION_TICKS = 600;
   private final boolean alwaysEdible = true;

   public ItemAlveoli(String name) {
      super(name, 64, (byte)0);
   }

   public int getUseDuration(ItemStack stack) {
      return 32;
   }

   public UseAction getUseAnimation(ItemStack stack) {
      return UseAction.EAT;
   }

   public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
      ItemStack stack = player.getItemInHand(hand);
      player.startUsingItem(hand);
      return new ActionResult(ActionResultType.SUCCESS, stack);
   }

   public ItemStack finishUsingItem(ItemStack stack, World world, LivingEntity eater) {
      if (eater instanceof PlayerEntity) {
         PlayerEntity p = (PlayerEntity)eater;
         if (!p.abilities.instabuild) {
            stack.shrink(1);
         }

         world.playSound((PlayerEntity)null, p.getX(), p.getY(), p.getZ(), SoundEvents.field_187739_dZ, SoundCategory.PLAYERS, 0.8F, 1.0F);
      }

      return stack;
   }

   public String func_77658_a() {
      return "item.srparasites." + this.getRegistryName().getPath();
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
      ResourceLocation rl = this.getRegistryName();
      String key = rl != null ? "tooltip.srparasites." + rl.getPath() : "tooltip.srparasites.alveoli";
      tooltip.add(I18n.get(key, new Object[0]));
   }
}
