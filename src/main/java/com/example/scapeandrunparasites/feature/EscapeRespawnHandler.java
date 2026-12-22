package com.example.scapeandrunparasites.feature;

import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class EscapeRespawnHandler {
   private static final String PERSIST_TAG = "PlayerPersisted";
   private static final String PENDING_TAG = "srp_escape_pending";

   @SubscribeEvent
   public void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
      if (!e.player.level.isClientSide) {
         if (SRPConfigWorld.escapeEnabled) {
            ServerPlayerEntity p = (ServerPlayerEntity)e.player;
            boolean pending = p.getEntityData().getCompound("PlayerPersisted").getBoolean("srp_escape_pending");
            if (pending) {
               p.getEntityData().getCompound("PlayerPersisted").putBoolean("srp_escape_pending", false);
               EscapeOnDeathHandler.clearOffer(p);
               BlockPos origin = p.blockPosition();
               int min = Math.max(0, SRPConfigWorld.escapeMinDistance);
               int max = Math.max(min, SRPConfigWorld.escapeMaxDistance);
               BlockPos target = findSafeRandom((ServerWorld)p.level, origin, min, max, 24);
               if (target != null) {
                  p.connection.teleport((double)target.getX() + (double)0.5F, (double)target.getY(), (double)target.getZ() + (double)0.5F, p.yRot, p.xRot);
               }

            }
         }
      }
   }

   private static BlockPos findSafeRandom(ServerWorld world, BlockPos origin, int min, int max, int tries) {
      Random r = world.random;

      for(int i = 0; i < tries; ++i) {
         double ang = r.nextDouble() * Math.PI * (double)2.0F;
         int dist = min + r.nextInt(Math.max(1, max - min + 1));
         int dx = origin.getX() + (int)Math.round(Math.cos(ang) * (double)dist);
         int dz = origin.getZ() + (int)Math.round(Math.sin(ang) * (double)dist);
         BlockPos top = world.getHeightmapPos(new BlockPos(dx, 0, dz));
         BlockPos solid = descendToSolid(world, top);
         if (solid != null && isSafe(world, solid)) {
            return solid.above();
         }
      }

      return null;
   }

   private static BlockPos descendToSolid(ServerWorld w, BlockPos start) {
      BlockPos pos = start;

      for(int i = 0; i < 16; ++i) {
         Material m = w.getBlockState(pos).getMaterial();
         if (m.isSolid()) {
            return pos;
         }

         pos = pos.below();
         if (pos.getY() <= 4) {
            break;
         }
      }

      return null;
   }

   private static boolean isSafe(ServerWorld w, BlockPos solid) {
      if (solid == null) {
         return false;
      } else {
         Material m = w.getBlockState(solid).getMaterial();
         if (m.isSolid() && m != Material.LEAVES) {
            BlockPos feet = solid.above();
            BlockPos head = feet.above();
            if (w.isEmptyBlock(feet) && w.isEmptyBlock(head)) {
               if (w.getBlockState(feet).getMaterial().isLiquid()) {
                  return false;
               } else {
                  return !w.getBlockState(head).getMaterial().isLiquid();
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }
}
