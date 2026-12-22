package com.example.scapeandrunparasites.util.handlers;

import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.item.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber
public final class RageSoundHandler {
   private static final String RAGE_SOUND_TIMER = "SRPRageSoundTimer";
   private static final int RAGE_SOUND_MIN_INTERVAL = 60;
   private static final int RAGE_SOUND_MAX_INTERVAL = 120;
   private static final float RAGE_SOUND_VOLUME = 0.3F;
   private static final float RAGE_SOUND_PITCH = 1.0F;

   private RageSoundHandler() {
   }

   @SubscribeEvent
   public static void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
      LivingEntity entity = event.getEntityLiving();
      if (entity != null && entity.level != null && !entity.level.isClientSide) {
         if (!entity.removed && !(entity.getHealth() <= 0.0F)) {
            if (!isBlacklisted(entity)) {
               EffectInstance rage = entity.getEffect(SRPPotions.RAGE_E.get());
               if (rage == null) {
                  entity.getEntityData().remove("SRPRageSoundTimer");
               } else {
                  CompoundNBT data = entity.getEntityData();
                  int timer = data.getInt("SRPRageSoundTimer");
                  if (timer > 0) {
                     data.putInt("SRPRageSoundTimer", timer - 1);
                  } else {
                     entity.level.playSound((PlayerEntity)null, entity.getX(), entity.getY(), entity.getZ(), SRPSounds.RAGE.get(), SoundCategory.HOSTILE, 0.3F, 1.0F + (entity.getRandom().nextFloat() - entity.getRandom().nextFloat()) * 0.1F);
                     data.putInt("SRPRageSoundTimer", getRandomInterval(entity));
                  }
               }
            }
         }
      }
   }

   private static int getRandomInterval(LivingEntity entity) {
      int min = Math.max(1, 60);
      int max = Math.max(min, 120);
      return min + entity.getRandom().nextInt(max - min + 1);
   }

   private static boolean isBlacklisted(LivingEntity entity) {
      if (entity instanceof PlayerEntity) {
         return true;
      } else if (entity instanceof ArmorStandEntity) {
         return true;
      } else {
         ResourceLocation id = EntityList.getType(entity);
         if (id == null) {
            return true;
         } else {
            String name = id.toString();
            return name.equals("minecraft:player") || name.equals("minecraft:armor_stand") || name.equals("srparasites:buglin") || name.equals("srparasites:biomass") || name.equals("srparasites:beckon_si") || name.equals("srparasites:beckon_sii") || name.equals("srparasites:beckon_siii") || name.equals("srparasites:beckon_siv") || name.equals("srparasites:rooter_si") || name.equals("srparasites:rooter_sii") || name.equals("srparasites:rooter_siii") || name.equals("srparasites:rooter_siv") || name.equals("srparasites:dispatcher_si") || name.equals("srparasites:dispatcher_sii") || name.equals("srparasites:dispatcher_siii") || name.equals("srparasites:dispatcher_siv") || name.equals("srparasites:movingflesh") || name.equals("srparasites:worker") || name.equals("srparasites:dispatcherten") || name.equals("srparasites:rooterball") || name.equals("srparasites:incompleteform_small") || name.equals("srparasites:incompleteform_medium") || name.equals("srparasites:crux_incomplete") || name.equals("srparasites:carrier_worm") || name.equals("srparasites:succor") || name.equals("srparasites:anc_pod");
         }
      }
   }
}
