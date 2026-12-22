package com.example.scapeandrunparasites.bestiary.cap;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class BestiaryCapEvents {
   private static final ResourceLocation KEY = new ResourceLocation("srparasites", "bestiary");

   @SubscribeEvent
   public void onAttachCaps(AttachCapabilitiesEvent<Entity> e) {
      if (e.getObject() instanceof PlayerEntity) {
         e.addCapability(KEY, new BestiaryProvider());
      }

   }

   @SubscribeEvent
   public void onPlayerClone(PlayerEvent.Clone e) {
      PlayerEntity oldP = e.getOriginal();
      PlayerEntity newP = e.getEntityPlayer();
      IBestiaryProgress oldCap = (IBestiaryProgress)oldP.getCapability(BestiaryCapability.CAP, (Direction)null);
      IBestiaryProgress newCap = (IBestiaryProgress)newP.getCapability(BestiaryCapability.CAP, (Direction)null);
      if (oldCap != null && newCap != null) {
         CompoundNBT tag = oldCap.serializeNBT();
         newCap.deserializeNBT(tag);
      }

   }
}
