package com.example.scapeandrunparasites.util.handlers;

import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class SRPDisloEventHandler {
   @SubscribeEvent
   public void eventDislo(PlayerInteractEvent.RightClickBlock event) {
      if (event.getHand() != Hand.MAIN_HAND) {
         ParasiteEventWorld.setDisloWorldPhase(event.getWorld(), SRPAttributes.EVENTRIGHTCLICKBLOCK, SRPConfigSystems.chanceEventRightClickB, SRPConfigSystems.disloCOTHSpy, event.getPos());
      }
   }

   @SubscribeEvent
   public void eventDislo(PlayerPickupXpEvent event) {
      ParasiteEventWorld.setDisloWorldPhase(event.getEntity().level, SRPAttributes.EVENTXPPICKUP, SRPConfigSystems.chanceEventXPPickUp, SRPConfigSystems.disloCOTHSpy, event.getEntityPlayer().blockPosition());
   }

   @SubscribeEvent
   public void eventDislo(EntityItemPickupEvent event) {
      ParasiteEventWorld.setDisloWorldPhase(event.getEntity().level, SRPAttributes.EVENTITEMPICKUP, SRPConfigSystems.chanceEventItemPickUp, SRPConfigSystems.disloCOTHSpy, event.getEntityPlayer().blockPosition());
   }

   @SubscribeEvent
   public void eventDislo(LivingHealEvent event) {
      if (event.getEntity() instanceof PlayerEntity) {
         ParasiteEventWorld.setDisloWorldPhase(event.getEntity().level, SRPAttributes.EVENTHEALING, SRPConfigSystems.chanceEventHealing, SRPConfigSystems.disloCOTHSpy, event.getEntityLiving().blockPosition());
      }
   }

   @SubscribeEvent
   public void eventDislo(LivingEntityUseItemEvent.Finish event) {
      ParasiteEventWorld.setDisloWorldPhase(event.getEntity().level, SRPAttributes.EVENTUSEITEM, SRPConfigSystems.chanceEventUsteItem, SRPConfigSystems.disloCOTHSpy, event.getEntityLiving().blockPosition());
   }

   @SubscribeEvent
   public void eventDislo(PlayerContainerEvent.Close event) {
      ParasiteEventWorld.setDisloWorldPhase(event.getEntity().level, SRPAttributes.EVENTMENUCLOSE, SRPConfigSystems.chanceEventMEnuClose, SRPConfigSystems.disloCOTHSpy, event.getEntityPlayer().blockPosition());
   }
}
