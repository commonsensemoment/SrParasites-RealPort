package com.example.scapeandrunparasites.potion;

import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.ArrayList;
import java.util.Collections;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;

public class PotionCorrosion extends SRPEffectBase {
   public PotionCorrosion(String name, boolean isBadEffectIn, int liquidColorIn, int IconIndexX, int IconIndexY) {
      super(name, isBadEffectIn, liquidColorIn, IconIndexX, IconIndexY);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level.isClientSide) {
         this.effectCorrosive(entity, amplifier);
      }
   }

   private void effectCorrosive(LivingEntity entity, int amplifier) {
      ArrayList<ItemStack> off = new ArrayList();
      Iterable<ItemStack> gear = entity.getArmorSlots();
      if (!gear.equals(Collections.emptyList())) {
         for(ItemStack part : gear) {
            if (!part.isEmpty() && part.isDamageableItem()) {
               off.add(part);
            }
         }

         if (!off.isEmpty()) {
            for(ItemStack part : off) {
               if ((double)part.getMaxDamage() * SRPConfigSystems.corrNot < (double)(part.getMaxDamage() - part.func_77952_i())) {
                  part.hurtAndBreak(SRPConfigSystems.corroValue, entity);
               }
            }
         }
      }

   }
}
