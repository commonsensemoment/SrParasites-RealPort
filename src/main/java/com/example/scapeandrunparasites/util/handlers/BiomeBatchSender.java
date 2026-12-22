package com.example.scapeandrunparasites.util.handlers;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.network.SRPPacketBiomeChangeBatch;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class BiomeBatchSender {
   @SubscribeEvent(
      priority = EventPriority.NORMAL
   )
   public void onServerTick(TickEvent.ServerTickEvent event) {
      if (event.phase == Phase.START) {
         Deque<BiomeUpdateQueue.BiomeUpdate> drained = BiomeUpdateQueue.drainUpTo(20);
         if (!drained.isEmpty()) {
            Map<Integer, List<SRPPacketBiomeChangeBatch.Entry>> batches = BiomeUpdateQueue.buildBatches(drained);

            for(Map.Entry<Integer, List<SRPPacketBiomeChangeBatch.Entry>> be : batches.entrySet()) {
               List<SRPPacketBiomeChangeBatch.Entry> entries = (List)be.getValue();

               for(int i = 0; i < entries.size(); i += 1024) {
                  int end = Math.min(i + 1024, entries.size());
                  List<SRPPacketBiomeChangeBatch.Entry> chunk = entries.subList(i, end);
                  SRPPacketBiomeChangeBatch packet = new SRPPacketBiomeChangeBatch(new ArrayList(chunk));

                  try {
                     SRPMain.network.sendToDimension(packet, (Integer)be.getKey());
                  } catch (Exception var12) {
                  }
               }
            }

         }
      }
   }
}
