package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfEnderman;
import com.example.scapeandrunparasites.init.SRPSounds;
import java.util.List;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemShrimp extends Item {
   public ItemShrimp(String name) {
      super(4, 0.4F, true);
      this.setRegistryName(name);
      this.stacksTo("srparasites." + name);
      this;
      this.func_77848_i();
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
      tooltip.add(TextFormatting.WHITE + I18n.get("tooltip.srparasites.shrimp.desc", new Object[0]));
      tooltip.add(TextFormatting.GRAY + I18n.get("tooltip.srparasites.shrimp.arrow", new Object[0]));
      tooltip.add(TextFormatting.DARK_AQUA + I18n.get("tooltip.srparasites.shrimp.ariral", new Object[0]));
   }

   protected void func_77849_c(ItemStack stack, World worldIn, PlayerEntity player) {
      super.func_77849_c(stack, worldIn, player);
      if (!worldIn.isClientSide && player != null) {
         worldIn.playSound((PlayerEntity)null, player.getX(), player.getY(), player.getZ(), SRPSounds.SHRIMP_EAT.get(), SoundCategory.PLAYERS, 0.8F, 0.95F + worldIn.random.nextFloat() * 0.1F);
      }

   }

   public boolean func_111207_a(ItemStack stack, PlayerEntity player, LivingEntity target, Hand hand) {
      if (!(target instanceof EntityInfEnderman)) {
         return false;
      } else {
         EntityInfEnderman enderman = (EntityInfEnderman)target;
         if (enderman.isAriral()) {
            return true;
         } else {
            if (!player.level.isClientSide) {
               enderman.setAriral(true);
               if (!player.abilities.instabuild) {
                  stack.shrink(1);
               }

               player.level.playSound((PlayerEntity)null, enderman.getX(), enderman.getY(), enderman.getZ(), SoundEvents.field_187739_dZ, SoundCategory.NEUTRAL, 0.6F, 0.9F + player.level.random.nextFloat() * 0.2F);
            }

            return true;
         }
      }
   }
}
