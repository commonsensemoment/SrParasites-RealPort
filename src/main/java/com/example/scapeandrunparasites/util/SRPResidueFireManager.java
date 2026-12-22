package com.example.scapeandrunparasites.util;

import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites"
)
public final class SRPResidueFireManager {
   private static final Map<Integer, Map<BlockPos, Integer>> TRACK = new HashMap();

   private SRPResidueFireManager() {
   }

   public static void lightAndTrack(World w, BlockPos pos, int ttl) {
      if (!w.isClientSide) {
         if (ttl > 0) {
            if (w.isEmptyBlock(pos)) {
               w.setBlock(pos, Blocks.FIRE.defaultBlockState(), 3);
            }

            ((Map)TRACK.computeIfAbsent(SRPSaveData.getDimId(w), (d) -> new HashMap())).put(pos.immutable(), ttl);
         }
      }
   }

   @SubscribeEvent
   public static void onWorldTick(TickEvent.WorldTickEvent e) {
      if (e.phase == Phase.END && !e.world.isClientSide) {
         int dim = SRPSaveData.getDimId(e.world);
         Map<BlockPos, Integer> m = (Map)TRACK.get(dim);
         if (m != null && !m.isEmpty()) {
            Iterator<Map.Entry<BlockPos, Integer>> it = m.entrySet().iterator();

            while(it.hasNext()) {
               Map.Entry<BlockPos, Integer> en = (Map.Entry)it.next();
               int left = (Integer)en.getValue() - 1;
               if (left <= 0) {
                  BlockPos p = (BlockPos)en.getKey();
                  if (e.world.getBlockState(p).getBlock() == Blocks.FIRE) {
                     e.world.removeBlock(p);
                  }

                  it.remove();
               } else {
                  en.setValue(left);
               }
            }

            if (m.isEmpty()) {
               TRACK.remove(dim);
            }

         }
      }
   }

   @SubscribeEvent
   public static void onWorldUnload(WorldEvent.Unload e) {
      if (!e.getWorld().isClientSide) {
         TRACK.remove(SRPSaveData.getDimId(e.getWorld()));
      }
   }
}
