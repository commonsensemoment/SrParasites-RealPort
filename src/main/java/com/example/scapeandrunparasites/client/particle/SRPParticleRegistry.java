package com.example.scapeandrunparasites.client.particle;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites",
   value = {Dist.CLIENT}
)
public class SRPParticleRegistry {
   private static TextureAtlasSprite PURE1;
   private static TextureAtlasSprite PURE2;

   @OnlyIn(Dist.CLIENT)
   @SubscribeEvent
   public static void onTextureStitch(TextureStitchEvent.Pre e) {
      TextureMap map = e.getMap();
      PURE1 = map.addSprite(new ResourceLocation("srparasites", "particle/pure1"));
      PURE2 = map.addSprite(new ResourceLocation("srparasites", "particle/pure2"));
   }

   @OnlyIn(Dist.CLIENT)
   public static TextureAtlasSprite randPureSprite(Random r) {
      return r.nextBoolean() ? PURE1 : PURE2;
   }

   @OnlyIn(Dist.CLIENT)
   public static void spawnPureBurst(World world, double x, double y, double z, int count, int kind) {
      if (PURE1 != null && PURE2 != null) {
         Random r = world.random;

         for(int i = 0; i < count; ++i) {
            TextureAtlasSprite sprite = (i & 1) == 0 ? PURE1 : PURE2;
            Particle p = new ParticlePure(world, x, y, z, kind, sprite);
            Minecraft.getInstance().particleEngine.add(p);
         }

      }
   }
}
