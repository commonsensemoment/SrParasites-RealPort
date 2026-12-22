package com.example.scapeandrunparasites.potion;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.Objects;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.stats.Stats;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import org.apache.logging.log4j.Level;

public class PotionNeedler extends SRPEffectBase {
   public PotionNeedler(String name, boolean isBadEffectIn, int liquidColorIn, int IconIndexX, int IconIndexY) {
      super(name, isBadEffectIn, liquidColorIn, IconIndexX, IconIndexY);
   }

   public void applyEffectTick(LivingEntity entity, int amplifier) {
      if (!entity.level.isClientSide) {
         this.effectNeedler(entity, amplifier);
      }
   }

   private void effectNeedler(LivingEntity entity, int amplifier) {
      if (amplifier >= SRPConfigSystems.needlerTerminal) {
         amplifier -= SRPConfigSystems.needlerTerminal;
         entity.removeEffect(SRPPotions.DLER_E.get());

         String mobName;
         try {
            mobName = EntityList.getType(entity).toString();
         } catch (Exception e) {
            SRPMain.logger.log(Level.ERROR, "Problem with needler and an entity", e);
            return;
         }

         if (ParasiteEventEntity.checkName(mobName, SRPConfigSystems.needlerImmuneList, SRPConfigSystems.needlerImmuneListWhite)) {
            return;
         }

         entity.addEffect(new EffectInstance(SRPPotions.DLER_E.get(), 400, amplifier, false, false));
         float f1 = entity.getHealth();
         if (f1 <= 0.0F) {
            return;
         }

         float damageE = entity.getMaxHealth() * SRPConfigSystems.needlerDamage;
         damageE = entity instanceof PlayerEntity ? Math.min(damageE, SRPConfigSystems.needlerMaxDamPlayer) : Math.min(damageE, SRPConfigSystems.needlerMaxDamMonster);
         entity.setHealth(f1 - damageE);
         entity.level.broadcastEntityEvent(entity, (byte)2);
         entity.level.explode(entity, entity.getX(), entity.getY(), entity.getZ(), 0.0F, false);
         if (entity.getHealth() <= 0.0F) {
            ItemStack itemstack = null;

            for(Hand enumhand : Hand.values()) {
               ItemStack itemstack1 = entity.getItemInHand(enumhand);
               if (itemstack1.getItem() == Items.TOTEM_OF_UNDYING) {
                  itemstack = itemstack1.copy();
                  itemstack1.shrink(1);
                  break;
               }
            }

            if (itemstack != null) {
               if (entity instanceof ServerPlayerEntity) {
                  ServerPlayerEntity entityplayermp = (ServerPlayerEntity)entity;
                  entityplayermp.awardStat((StatBase)Objects.requireNonNull(Stats.func_188057_b(Items.TOTEM_OF_UNDYING)));
                  CriteriaTriggers.USED_TOTEM.trigger(entityplayermp, itemstack);
               }

               entity.setHealth(1.0F);
               entity.removeAllEffects();
               entity.addEffect(new EffectInstance(Effects.HUNGER, 900, 1));
               entity.addEffect(new EffectInstance(Effects.ABSORPTION, 100, 1));
               entity.level.broadcastEntityEvent(entity, (byte)35);
            } else {
               entity.die(DamageSource.MAGIC);
            }
         }
      }

   }
}
