package com.example.scapeandrunparasites.util.handlers;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.celestial.CelestialNightData;
import java.util.Random;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class ShrimpDropHandler {
   @SubscribeEvent
   public void onLivingDrops(LivingDropsEvent event) {
      if (event.getEntityLiving() instanceof LivingEntity) {
         if (event.getEntity().level != null && !event.getEntity().level.isClientSide) {
            LivingEntity entity = event.getEntityLiving();
            if (this.isSRPMob(entity)) {
               if (this.isArrowCelestialActive(entity)) {
                  Random rand = entity.getRandom();
                  if (!(rand.nextFloat() >= 0.25F)) {
                     int count = 1 + rand.nextInt(5);
                     ItemStack stack = new ItemStack(SRPItems.shrimp.get(), count);
                     BlockPos pos = entity.blockPosition();
                     ItemEntity drop = new ItemEntity(entity.level, (double)pos.getX() + (double)0.5F, (double)pos.getY() + (double)0.5F, (double)pos.getZ() + (double)0.5F, stack);
                     event.getDrops().add(drop);
                  }
               }
            }
         }
      }
   }

   private boolean isSRPMob(LivingEntity entity) {
      return entity instanceof EntityParasiteBase;
   }

   private boolean isArrowCelestialActive(LivingEntity entity) {
      if (entity != null && entity.level != null && !entity.level.isClientSide) {
         if (!entity.level.dimensionType().natural()) {
            return false;
         } else {
            int dim = SRPSaveData.getDimId(entity.level);
            CelestialNightData nightData = CelestialNightData.get(entity.level);
            if (nightData == null) {
               return false;
            } else {
               CelestialNightData.DimState state = nightData.getOrCreate(dim);
               return state.active.contains("arrow") || state.forced.contains("arrow");
            }
         }
      } else {
         return false;
      }
   }
}
