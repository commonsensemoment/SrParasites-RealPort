package com.example.scapeandrunparasites.bestiary;

import com.example.scapeandrunparasites.bestiary.cap.BestiaryCapability;
import com.example.scapeandrunparasites.bestiary.cap.IBestiaryProgress;
import com.example.scapeandrunparasites.bestiary.net.BestiaryNetwork;
import com.example.scapeandrunparasites.bestiary.net.PacketBestiarySync;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class PotionDiscoveryHandler {
   @SubscribeEvent
   public void onPotionAdded(PotionEvent.PotionAddedEvent e) {
      if (e.getEntityLiving() != null && e.getEntityLiving().level != null) {
         if (!e.getEntityLiving().level.isClientSide) {
            if (e.getEntityLiving() instanceof ServerPlayerEntity) {
               ServerPlayerEntity p = (ServerPlayerEntity)e.getEntityLiving();
               EffectInstance pe = e.getPotionEffect();
               if (pe != null) {
                  Effect potion = pe.getEffect();
                  ResourceLocation rl = potion.getRegistryName();
                  if (rl != null) {
                     if ("srparasites".equals(rl.getNamespace())) {
                        IBestiaryProgress prog = (IBestiaryProgress)p.getCapability(BestiaryCapability.CAP, (Direction)null);
                        if (prog != null) {
                           String id = rl.getPath();
                           if (!prog.hasSeenEffect(id)) {
                              prog.markEffectSeen(id);
                              BestiaryNetwork.CH.sendTo(new PacketBestiarySync(prog), p);
                           }

                        }
                     }
                  }
               }
            }
         }
      }
   }
}
