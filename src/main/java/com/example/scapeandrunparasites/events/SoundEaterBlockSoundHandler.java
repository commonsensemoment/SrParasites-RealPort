package com.example.scapeandrunparasites.events;

import com.example.scapeandrunparasites.entity.ai.SoundEaterSoundHelper;
import net.minecraft.world.World;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites"
)
public class SoundEaterBlockSoundHandler {
   @SubscribeEvent
   public static void onBlockBreak(BlockEvent.BreakEvent event) {
      World world = event.getWorld();
      if (!world.isClientSide) {
         SoundEaterSoundHelper.broadcastSound(world, event.getPos(), (double)16.0F, 100);
      }
   }

   @SubscribeEvent
   public static void onBlockPlace(BlockEvent.PlaceEvent event) {
      World world = event.getWorld();
      if (!world.isClientSide) {
         SoundEaterSoundHelper.broadcastSound(world, event.getPos(), (double)12.0F, 80);
      }
   }
}
