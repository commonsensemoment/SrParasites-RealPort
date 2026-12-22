package com.example.scapeandrunparasites.advancements;

import net.minecraftforge.fml.network.PacketDistributor;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.MsgQlipShake;
import com.example.scapeandrunparasites.network.SRPNetwork;
import com.example.scapeandrunparasites.world.SRPSaveData;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class BeckonStage4DetectedAdvancement {
   private static final ResourceLocation ADV_ID = new ResourceLocation("srparasites", "monument");
   private static final String CRITERION = "detected_beckon_siv";
   private static final double RANGE_SQ = (double)65536.0F;

   public static void register() {
      MinecraftForge.EVENT_BUS.register(new BeckonStage4DetectedAdvancement());
   }

   @SubscribeEvent
   public void onEntityJoinWorld(EntityJoinWorldEvent e) {
      if (!e.getWorld().isClientSide) {
         Entity ent = e.getEntity();
         ResourceLocation id = EntityList.getType(ent);
         if (id != null) {
            if ("srparasites".equals(id.getNamespace())) {
               if ("beckon_siv".equals(id.getPath())) {
                  ServerWorld ws = (ServerWorld)e.getWorld();

                  for(ServerPlayerEntity p : ws.getServer().getPlayerList().getPlayers()) {
                     if (SRPSaveData.getDimId(p.level) == SRPSaveData.getDimId(ws) && !(p.distanceToSqr(ent) > (double)65536.0F)) {
                        Advancement adv = p.getServer().getAdvancements().getAdvancement(ADV_ID);
                        boolean granted = adv != null && p.getAdvancements().award(adv, "detected_beckon_siv");
                        if (granted) {
                           SoundEvent se = SRPSounds.DISLO_11.get();
                           if (se != null) {
                              p.connection.send(new SPacketSoundEffect(se, SoundCategory.MASTER, p.getX(), p.getY(), p.getZ(), 1.0F, 1.0F));
                              p.level.playSound((PlayerEntity)null, p.getX(), p.getY(), p.getZ(), se, SoundCategory.MASTER, 1.0F, 1.0F);
                           }

                           SRPNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> (ServerPlayerEntity)p), new MsgQlipShake(0, 20, true, true, 4.0F));
                        }
                     }
                  }

               }
            }
         }
      }
   }
}
