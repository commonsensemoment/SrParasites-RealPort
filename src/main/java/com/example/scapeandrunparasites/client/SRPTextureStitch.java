package com.example.scapeandrunparasites.client;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(
   modid = "srparasites",
   value = {Dist.CLIENT}
)
public final class SRPTextureStitch {
   private SRPTextureStitch() {
   }

   @SubscribeEvent
   public static void onTextureStitchPre(TextureStitchEvent.Pre event) {
      TextureMap map = event.getMap();
      map.addSprite(new ResourceLocation("srparasites", "blocks/arraytowertexture"));
      map.addSprite(new ResourceLocation("srparasites", "blocks/arraytowertextureon"));
   }
}
