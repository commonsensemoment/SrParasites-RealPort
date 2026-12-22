package com.example.scapeandrunparasites.events;

import com.example.scapeandrunparasites.entity.ai.SoundEaterSoundHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites"
)
public class SoundEaterArrowImpactHandler {
   @SubscribeEvent
   public static void onProjectileImpact(ProjectileImpactEvent event) {
      if (event.getRayTraceResult() != null) {
         if (event.getEntity() instanceof IProjectile) {
            World world = event.getEntity().level;
            if (!world.isClientSide) {
               BlockPos hitPos = event.getRayTraceResult().getBlockPos();
               if (hitPos == null) {
                  hitPos = new BlockPos(event.getEntity());
               }

               SoundEaterSoundHelper.broadcastSound(world, hitPos, (double)18.0F, 120);
            }
         }
      }
   }
}
