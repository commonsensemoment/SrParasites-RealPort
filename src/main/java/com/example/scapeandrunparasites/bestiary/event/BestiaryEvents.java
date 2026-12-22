package com.example.scapeandrunparasites.bestiary.event;

import com.example.scapeandrunparasites.bestiary.ParasiteTier;
import com.example.scapeandrunparasites.bestiary.SRPBestiaryRegistry;
import com.example.scapeandrunparasites.bestiary.cap.BestiaryCapability;
import com.example.scapeandrunparasites.bestiary.cap.IBestiaryProgress;
import java.lang.reflect.Field;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class BestiaryEvents {
   @SubscribeEvent
   public void onLivingDeath(LivingDeathEvent e) {
      if (e.getSource() != null && e.getSource().getEntity() instanceof PlayerEntity) {
         PlayerEntity p = (PlayerEntity)e.getSource().getEntity();
         IBestiaryProgress prog = (IBestiaryProgress)p.getCapability(BestiaryCapability.CAP, (Direction)null);
         if (prog != null) {
            LivingEntity mob = e.getEntityLiving();
            ResourceLocation key = EntityList.getType(mob);
            if (key != null) {
               String mobId = key.toString();
               prog.addKill(mobId, 1);
               prog.markMobSeen(mobId);
               ParasiteTier tier = null;

               for(Object be : SRPBestiaryRegistry.all()) {
                  try {
                     Field fMobId = be.getClass().getField("mobId");
                     Field fTier = be.getClass().getField("tier");
                     Object idObj = fMobId.get(be);
                     if (idObj instanceof String && mobId.equals(idObj)) {
                        Object tierObj = fTier.get(be);
                        if (tierObj instanceof ParasiteTier) {
                           tier = (ParasiteTier)tierObj;
                        }
                        break;
                     }
                  } catch (Throwable var14) {
                  }
               }

               if (tier != null) {
                  prog.markTierSeen(tier);
               }

            }
         }
      }
   }
}
