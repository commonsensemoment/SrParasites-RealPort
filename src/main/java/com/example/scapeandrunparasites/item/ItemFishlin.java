package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.init.SRPPotions;
import java.util.List;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemFishlin extends ItemBase {
   private static final int HUNGER = 3;
   private static final float SATURATION = 0.2F;
   private final boolean alwaysEdible = true;

   public ItemFishlin(String name) {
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

         p.func_71024_bL().func_75122_a(3, 0.2F);
         world.playSound((PlayerEntity)null, p.getX(), p.getY(), p.getZ(), SoundEvents.field_187739_dZ, SoundCategory.PLAYERS, 0.8F, 1.0F);
         p.hurt(DamageSource.MAGIC, 8.0F);
         p.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 4800, 1, false, false));
      }

      return stack;
   }

   public String func_77658_a() {
      return "item.srparasites." + this.getRegistryName().getPath();
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
      tooltip.add(I18n.get("tooltip.srparasites.fishlin", new Object[0]));
   }
}
