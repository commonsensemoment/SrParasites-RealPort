package com.example.scapeandrunparasites.bestiary;

import com.example.scapeandrunparasites.bestiary.cap.BestiaryCapability;
import com.example.scapeandrunparasites.bestiary.cap.IBestiaryProgress;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class BestiaryCombatStatsHandler {
   @SubscribeEvent
   public void onLivingDamage(LivingDamageEvent event) {
      if (event != null && !event.isCanceled()) {
         LivingEntity target = event.getEntityLiving();
         if (target != null) {
            float amount = event.getAmount();
            if (!(amount <= 0.0F)) {
               Entity trueAttacker = getTrueAttacker(event.getSource());
               if (isParasite(target) && trueAttacker instanceof PlayerEntity) {
                  PlayerEntity player = (PlayerEntity)trueAttacker;
                  IBestiaryProgress prog = (IBestiaryProgress)player.getCapability(BestiaryCapability.CAP, (Direction)null);
                  if (prog != null) {
                     prog.addDamageToParasites(amount);
                  }

               } else {
                  if (target instanceof PlayerEntity && isParasite(trueAttacker)) {
                     PlayerEntity player = (PlayerEntity)target;
                     IBestiaryProgress prog = (IBestiaryProgress)player.getCapability(BestiaryCapability.CAP, (Direction)null);
                     if (prog != null) {
                        prog.addDamageFromParasites(amount);
                     }
                  }

               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onLivingDeath(LivingDeathEvent event) {
      if (event != null && !event.isCanceled()) {
         LivingEntity dead = event.getEntityLiving();
         if (dead instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity)dead;
            Entity trueAttacker = getTrueAttacker(event.getSource());
            if (isParasite(trueAttacker)) {
               IBestiaryProgress prog = (IBestiaryProgress)player.getCapability(BestiaryCapability.CAP, (Direction)null);
               if (prog != null) {
                  prog.addDeathsByParasites(1);
               }
            }

         }
      }
   }

   @SubscribeEvent
   public void onPlayerClone(PlayerEvent.Clone event) {
      if (event != null) {
         if (event.getOriginal() != null && event.getEntityPlayer() != null) {
            IBestiaryProgress oldProg = (IBestiaryProgress)event.getOriginal().getCapability(BestiaryCapability.CAP, (Direction)null);
            IBestiaryProgress newProg = (IBestiaryProgress)event.getEntityPlayer().getCapability(BestiaryCapability.CAP, (Direction)null);
            if (oldProg != null && newProg != null) {
               newProg.copyCombatStatsFrom(oldProg);
            }

         }
      }
   }

   private static Entity getTrueAttacker(DamageSource source) {
      if (source == null) {
         return null;
      } else {
         Entity trueSource = source.getEntity();
         if (trueSource != null) {
            return trueSource;
         } else {
            Entity immediate = source.getEntity();
            if (immediate instanceof AbstractArrowEntity) {
               Entity shooter = ((AbstractArrowEntity)immediate).field_70250_c;
               if (shooter != null) {
                  return shooter;
               }
            }

            return immediate instanceof IProjectile ? immediate : immediate;
         }
      }
   }

   private static boolean isParasite(Entity entity) {
      if (entity == null) {
         return false;
      } else if (entity instanceof EntityParasiteBase) {
         return true;
      } else {
         ResourceLocation key = BestiaryCombatStatsHandler.EntityListSafe.getKey(entity);
         return key != null && "srparasites".equals(key.getNamespace());
      }
   }

   private static final class EntityListSafe {
      private static ResourceLocation getKey(Entity entity) {
         try {
            return EntityList.getType(entity);
         } catch (Throwable var2) {
            return null;
         }
      }
   }
}
