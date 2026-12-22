package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.init.SRPPotions;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class ItemThornshadeDecanter extends ItemBase {
   private static final int EFFECT_DURATION_TICKS = 400;

   public ItemThornshadeDecanter() {
      super("thornshade_decanter", 16, (byte)29);
   }

   public int getUseDuration(ItemStack stack) {
      return 32;
   }

   public UseAction getUseAnimation(ItemStack stack) {
      return UseAction.DRINK;
   }

   public ActionResult<ItemStack> use(World worldIn, PlayerEntity playerIn, Hand handIn) {
      ItemStack stack = playerIn.getItemInHand(handIn);
      playerIn.startUsingItem(handIn);
      return new ActionResult(ActionResultType.SUCCESS, stack);
   }

   public ItemStack finishUsingItem(ItemStack stack, World worldIn, LivingEntity entityLiving) {
      if (entityLiving instanceof PlayerEntity) {
         PlayerEntity player = (PlayerEntity)entityLiving;
         if (!worldIn.isClientSide) {
            player.addEffect(new EffectInstance(SRPPotions.THORNSHADE_THORNS_E, 400, 0, false, true));
         }

         if (!player.abilities.instabuild) {
            stack.shrink(1);
         }
      }

      return stack;
   }
}
