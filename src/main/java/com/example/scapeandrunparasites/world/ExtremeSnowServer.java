package com.example.scapeandrunparasites.world;

import java.util.Collections;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites",
   value = {Dist.SERVER}
)
public final class ExtremeSnowServer {
   private ExtremeSnowServer() {
   }

   @SubscribeEvent
   public static void onWorldTick(TickEvent.WorldTickEvent e) {
      if (e.phase == Phase.END) {
         World w = e.world;
         ExtremeSnowData data = ExtremeSnowData.get(w);
         if (data.isEnabled()) {
            List<ServerPlayerEntity> players = w.getServer() != null ? w.getServer().getPlayerList().getPlayers() : Collections.emptyList();
            int triesPerPlayer = (int)(12.0F + 48.0F * data.getIntensity());
            int radius = 18;

            for(ServerPlayerEntity p : players) {
               if (p.level == w) {
                  for(int i = 0; i < triesPerPlayer; ++i) {
                     int x = (int)(p.getX() + (double)(w.random.nextInt(radius * 2 + 1) - radius));
                     int z = (int)(p.getZ() + (double)(w.random.nextInt(radius * 2 + 1) - radius));
                     BlockPos base = new BlockPos(x, (int)p.getY(), z);
                     BlockPos hit = w.func_175725_q(base);
                     boolean force = ExtremeSnowData.get(w).isForceAnywhere();
                     if (w.canSeeSky(hit) && (force || w.func_175708_f(hit, false))) {
                        BlockState stateAt = w.getBlockState(hit);
                        if (stateAt.getBlock() == Blocks.SNOW) {
                           int layers = (Integer)stateAt.getValue(SnowBlock.field_176315_a);
                           if (layers < 8) {
                              w.setBlock(hit, stateAt.setValue(SnowBlock.field_176315_a, layers + 1), 2);
                           }
                        } else if (stateAt.getBlock().isAir(stateAt, w, hit)) {
                           w.setBlock(hit, Blocks.SNOW.defaultBlockState().setValue(SnowBlock.field_176315_a, 1), 2);
                        }
                     }
                  }
               }
            }

         }
      }
   }
}
