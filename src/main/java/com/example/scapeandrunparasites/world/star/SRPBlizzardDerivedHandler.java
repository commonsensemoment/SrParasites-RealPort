package com.example.scapeandrunparasites.world.star;

import net.minecraftforge.fml.network.PacketDistributor;
import com.example.scapeandrunparasites.entity.monster.derived.EntityHeblu;
import com.example.scapeandrunparasites.entity.monster.derived.EntityKirin;
import com.example.scapeandrunparasites.network.MsgSyncBlizzardReverse;
import com.example.scapeandrunparasites.network.SRPNetwork;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites"
)
public final class SRPBlizzardDerivedHandler {
   private static final double RANGE = (double)100.0F;
   private static final double RANGE_SQ = (double)10000.0F;
   private static final Map<UUID, Boolean> LAST_STATE = new HashMap();

   private SRPBlizzardDerivedHandler() {
   }

   @SubscribeEvent
   public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
      if (event.phase == Phase.END) {
         if (event.player instanceof ServerPlayerEntity) {
            ServerPlayerEntity player = (ServerPlayerEntity)event.player;
            if (!player.level.isClientSide) {
               if (player.tickCount % 10 == 0) {
                  boolean reverse = shouldReverse(player);
                  UUID id = player.getUUID();
                  Boolean previous = (Boolean)LAST_STATE.get(id);
                  if (previous == null || previous != reverse) {
                     LAST_STATE.put(id, reverse);
                     SRPNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity)player), new MsgSyncBlizzardReverse(reverse));
                  }

               }
            }
         }
      }
   }

   private static boolean shouldReverse(ServerPlayerEntity player) {
      World world = player.level;
      if (world.field_73011_w != null && SRPSaveData.getDimId(world) == 0) {
         if (SRPStarWorldData.get(world).getStarType() != 1) {
            return false;
         } else {
            AxisAlignedBB area = player.getBoundingBox().inflate((double)100.0F);

            for(EntityHeblu entity : world.getEntitiesOfClass(EntityHeblu.class, area)) {
               if (!entity.removed && player.distanceToSqr(entity) <= (double)10000.0F) {
                  return true;
               }
            }

            for(EntityKirin entity : world.getEntitiesOfClass(EntityKirin.class, area)) {
               if (!entity.removed && player.distanceToSqr(entity) <= (double)10000.0F) {
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      LAST_STATE.remove(event.player.getUUID());
   }
}
