package com.example.scapeandrunparasites.feature;

import net.minecraftforge.fml.network.PacketDistributor;
import com.example.scapeandrunparasites.network.SRPNetwork;
import com.example.scapeandrunparasites.network.msg.S2CSetEscapeOffer;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class EscapeOnDeathHandler {
   private static final String PERSIST_TAG = "PlayerPersisted";
   private static final String OFFER_TAG = "srp_offer_escape";
   private static final String WINDOW_TAG = "srp_death_window";
   private static final long WINDOW_MS = 60000L;
   private static final int THRESHOLD = 5;
   private static final Map<UUID, Deque<Long>> streaks = new HashMap();

   private static boolean isSrparasitesCause(LivingDeathEvent e) {
      if (e.getSource() == null) {
         return false;
      } else if (e.getSource().getEntity() != null && e.getSource().getEntity().getClass().getName().startsWith("com.example.scapeandrunparasites")) {
         return true;
      } else if (e.getSource().getEntity() != null && e.getSource().getEntity().getClass().getName().startsWith("com.example.scapeandrunparasites")) {
         return true;
      } else {
         String dmg = e.getSource().msgId == null ? "" : e.getSource().msgId;
         return dmg.contains("srparasites");
      }
   }

   @SubscribeEvent
   public void onDeath(LivingDeathEvent e) {
      if (e.getEntity() instanceof ServerPlayerEntity) {
         if (SRPConfigWorld.escapeEnabled) {
            if (isSrparasitesCause(e)) {
               ServerPlayerEntity p = (ServerPlayerEntity)e.getEntity();
               long nowMs = p.level.getGameTime() * 50L;
               Deque<Long> q = (Deque)streaks.computeIfAbsent(p.getUUID(), (k) -> new ArrayDeque());
               q.addLast(nowMs);

               while(!q.isEmpty() && nowMs - (Long)q.peekFirst() > 60000L) {
                  q.removeFirst();
               }

               boolean offer = q.size() > 5;
               CompoundNBT persisted = p.getEntityData().getCompound("PlayerPersisted");
               persisted.putBoolean("srp_offer_escape", offer);
               persisted.putLong("srp_death_window", nowMs);
               p.getEntityData().put("PlayerPersisted", persisted);
               SRPNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity)p), new S2CSetEscapeOffer(offer));
            }
         }
      }
   }

   public static void clearOffer(ServerPlayerEntity p) {
      CompoundNBT persisted = p.getEntityData().getCompound("PlayerPersisted");
      persisted.putBoolean("srp_offer_escape", false);
      p.getEntityData().put("PlayerPersisted", persisted);
      SRPNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity)p), new S2CSetEscapeOffer(false));
   }
}
