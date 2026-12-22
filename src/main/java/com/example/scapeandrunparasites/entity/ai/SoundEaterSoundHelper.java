package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.monster.infected.EntityInfHuman;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SoundEaterSoundHelper {
   public static void broadcastSound(World world, BlockPos pos, double radius, int lifeTicks) {
      if (world != null && !world.isClientSide) {
         AxisAlignedBB box = (new AxisAlignedBB(pos)).inflate(radius, radius, radius);

         for(EntityInfHuman human : world.getEntitiesOfClass(EntityInfHuman.class, box)) {
            if (human.getSkin() == 111) {
               human.notifyHeardSound(pos, lifeTicks);
            }
         }

      }
   }
}
