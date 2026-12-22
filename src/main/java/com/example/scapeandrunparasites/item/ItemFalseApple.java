package com.example.scapeandrunparasites.item;

import java.util.List;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemFalseApple extends ItemBase {
   private static final int HUNGER = 4;
   private static final float SATURATION = 0.3F;
   private static final int BUGLIN_COUNT = 5;
   private static final ResourceLocation BUGLIN_ID = new ResourceLocation("srparasites", "buglin");
   private boolean alwaysEdible = true;

   public ItemFalseApple(String name) {
      super(name, 64, (byte)0);
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
      tooltip.add(I18n.get("tooltip.srparasites.false_apple", new Object[0]));
   }

   public int getUseDuration(ItemStack stack) {
      return 32;
   }

   public UseAction getUseAnimation(ItemStack stack) {
      return UseAction.EAT;
   }

   public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (!this.alwaysEdible && !player.func_71024_bL().func_75121_c()) {
         return new ActionResult(ActionResultType.FAIL, stack);
      } else {
         player.startUsingItem(hand);
         return new ActionResult(ActionResultType.SUCCESS, stack);
      }
   }

   public ItemStack finishUsingItem(ItemStack stack, World world, LivingEntity eater) {
      if (eater instanceof PlayerEntity) {
         PlayerEntity player = (PlayerEntity)eater;
         if (!player.abilities.instabuild) {
            stack.shrink(1);
         }

         player.func_71024_bL().func_75122_a(4, 0.3F);
         world.playSound((PlayerEntity)null, player.getX(), player.getY(), player.getZ(), SoundEvents.field_187739_dZ, SoundCategory.PLAYERS, 0.8F, 1.0F);
         player.addEffect(new EffectInstance(Effects.CONFUSION, 200, 0));
         player.addEffect(new EffectInstance(Effects.REGENERATION, 600, 0));
         if (!world.isClientSide) {
            for(int i = 0; i < 5; ++i) {
               Entity e = EntityList.create(BUGLIN_ID, world);
               if (e != null) {
                  double offX = (world.random.nextDouble() - (double)0.5F) * 0.8;
                  double offZ = (world.random.nextDouble() - (double)0.5F) * 0.8;
                  e.moveTo(player.getX() + offX, player.getY(), player.getZ() + offZ, world.random.nextFloat() * 360.0F, 0.0F);
                  world.addFreshEntity(e);
               }
            }
         }
      }

      return stack;
   }

   public String func_77658_a() {
      return "item.srparasites." + this.getRegistryName().getPath();
   }
}
