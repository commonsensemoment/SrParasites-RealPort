package com.example.scapeandrunparasites.util;

import com.example.scapeandrunparasites.block.BlockInfestedRemain;
import net.minecraft.block.BlockState;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites"
)
public final class SRPRemainHooks {
   private SRPRemainHooks() {
   }

   @SubscribeEvent
   public static void onLightningSpawn(EntityJoinWorldEvent e) {
      if (e.getEntity() instanceof LightningBoltEntity) {
         World w = e.getWorld();
         if (!w.isClientSide) {
            BlockPos strike = e.getEntity().blockPosition();
            int r = 5;
            BlockPos.MutableBlockPos cur = new BlockPos.MutableBlockPos();

            for(int dx = -r; dx <= r; ++dx) {
               for(int dy = -r; dy <= r; ++dy) {
                  for(int dz = -r; dz <= r; ++dz) {
                     cur.set(strike.getX() + dx, strike.getY() + dy, strike.getZ() + dz);
                     BlockState s = w.getBlockState(cur);
                     if (s.getBlock() instanceof BlockInfestedRemain) {
                        w.removeBlock(cur);
                     }
                  }
               }
            }

         }
      }
   }
}
