package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.client.shader.BreatheShaderManager;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPPotions;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class ItemAlveolarFluid extends Item {
   private static final int DURATION = 600;

   private void init(String name) {
      this.setRegistryName(name);
      this.stacksTo("srparasites." + name);
      this;
      SRPItems.SRP_ITEMS.get().add(this);
   }

   public ItemAlveolarFluid(String name) {
      this.init(name);
   }

   public int getUseDuration(ItemStack stack) {
      return 32;
   }

   public UseAction getUseAnimation(ItemStack stack) {
      return UseAction.DRINK;
   }

   public ActionResult<ItemStack> use(World w, PlayerEntity p, Hand hand) {
      p.startUsingItem(hand);
      return new ActionResult(ActionResultType.SUCCESS, p.getItemInHand(hand));
   }

   public ItemStack finishUsingItem(ItemStack stack, World w, LivingEntity entity) {
      if (!w.isClientSide) {
         entity.addEffect(new EffectInstance(Effects.DIG_SPEED, 600, 0));
         entity.addEffect(new EffectInstance(Effects.MOVEMENT_SPEED, 600, 0));
         entity.addEffect(new EffectInstance(SRPPotions.VIRA_E.get(), 600, 2));
      }

      if (w.isClientSide && entity instanceof PlayerEntity) {
         BreatheShaderManager.get().enableFor(600);
      }

      PlayerEntity player = entity instanceof PlayerEntity ? (PlayerEntity)entity : null;
      if (player == null || !player.abilities.instabuild) {
         stack.shrink(1);
         if (player != null) {
            ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
            if (stack.isEmpty()) {
               return bottle;
            }

            if (!player.inventory.add(bottle)) {
               player.drop(bottle, false);
            }
         }
      }

      return stack;
   }
}
