package com.example.scapeandrunparasites.util;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPWorldData;
import com.example.scapeandrunparasites.world.SRPWorldEntitySpawner;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EIVUtil {
   public static void createRandomOrigin(World worldIn, int min, int max) {
      if (SRPConfigWorld.originActivated) {
         if (!SRPWorldEntitySpawner.triggerSPAWNING) {
            SRPWorldData data = SRPWorldData.get(worldIn);
            int number = data.getorigins("x").size();
            if (number == 0) {
               if (worldIn.random.nextInt(SRPConfigWorld.originCreatingRandZero) != 0) {
                  return;
               }
            } else if (worldIn.random.nextInt(SRPConfigWorld.originCreatingRand) != 0) {
               return;
            }

            if (!worldIn.players.isEmpty()) {
               PlayerEntity player = (PlayerEntity)worldIn.players.get(worldIn.random.nextInt(worldIn.players.size()));
               double distance;
               if (max <= min) {
                  distance = (double)min;
               } else {
                  distance = (double)min + worldIn.random.nextDouble() * (double)(max - min);
               }

               double angle = worldIn.random.nextDouble() * Math.PI * (double)2.0F;
               int dx = (int)Math.round(Math.cos(angle) * distance);
               int dz = (int)Math.round(Math.sin(angle) * distance);
               BlockPos pos = player.blockPosition().offset(dx, 64, dz);
               int key = data.setOrigin(worldIn, pos.getX(), pos.getY(), pos.getZ(), SRPConfigWorld.originHealth, SRPConfigWorld.originRadius);
               if (key == 1 && !SRPConfigWorld.originNewMess.isEmpty()) {
                  ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigWorld.originNewMess, 400);
               }

               if (key == 2 && !SRPConfigWorld.originNewOutbreakMess.isEmpty()) {
                  ParasiteEventEntity.alertAllPlayerSer(worldIn, SRPConfigWorld.originNewOutbreakMess, 401);
               }

               double horizontalDistance = Math.sqrt((double)(dx * dx + dz * dz));
               double trueDistance = player.distanceToSqr((double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
               SRPMain.logger.debug("[EIV DEBUG] RANDOM_ORIGIN result. Player={} playerPos={} originPos={} dx={} dz={} horizontalDistance={} trueDistance={} min={} max={} health={} radius={} resultKey={} totalOrigins={}", new Object[]{player.getString(), player.blockPosition(), pos, dx, dz, String.format("%.2f", horizontalDistance), String.format("%.2f", trueDistance), min, max, SRPConfigWorld.originHealth, SRPConfigWorld.originRadius, key, data.getorigins("x").size()});
            }
         }
      }
   }
}
