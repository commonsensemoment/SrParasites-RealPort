package com.example.scapeandrunparasites.advancements;

import com.example.scapeandrunparasites.world.SRPSaveData;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class EnemyOfMyEnemyAdvancement {
   private static final ResourceLocation ADV_ID = new ResourceLocation("srparasites", "enemy_enemy");
   private static final String CRITERION = "creeper_killed_parasite";
   private static final double RADIUS_SQ = (double)4096.0F;

   public static void register() {
      MinecraftForge.EVENT_BUS.register(new EnemyOfMyEnemyAdvancement());
   }

   @SubscribeEvent
   public void onLivingDeath(LivingDeathEvent e) {
      if (!e.getEntityLiving().level.isClientSide) {
         Entity killer = e.getSource().getEntity();
         if (killer instanceof CreeperEntity) {
            LivingEntity victim = e.getEntityLiving();
            ResourceLocation id = EntityList.getType(victim);
            if (id != null) {
               if ("srparasites".equals(id.getNamespace())) {
                  ServerWorld ws = (ServerWorld)e.getEntity().level;

                  for(ServerPlayerEntity p : ws.getServer().getPlayerList().getPlayers()) {
                     if (SRPSaveData.getDimId(p.level) == SRPSaveData.getDimId(ws) && !(p.distanceToSqr(e.getEntity()) > (double)4096.0F)) {
                        Advancement adv = p.getServer().getAdvancements().getAdvancement(ADV_ID);
                        if (adv != null) {
                           p.getAdvancements().award(adv, "creeper_killed_parasite");
                        }
                     }
                  }

               }
            }
         }
      }
   }
}
