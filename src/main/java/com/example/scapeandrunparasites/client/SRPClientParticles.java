package com.example.scapeandrunparasites.client;

import com.example.scapeandrunparasites.client.particle.ParticleKirinWarning;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber({Dist.CLIENT})
public final class SRPClientParticles {
   public static final TextureAtlasSprite[] INFESTED_LEAF = new TextureAtlasSprite[4];
   public static TextureAtlasSprite KIRIN_WARNING;

   private SRPClientParticles() {
   }

   @SubscribeEvent
   public static void onTextureStitch(TextureStitchEvent.Pre e) {
      TextureMap map = e.getMap();
      INFESTED_LEAF[0] = map.addSprite(new ResourceLocation("srparasites:particle/infested_leaves"));
      INFESTED_LEAF[1] = map.addSprite(new ResourceLocation("srparasites:particle/infested_leaves2"));
      INFESTED_LEAF[2] = map.addSprite(new ResourceLocation("srparasites:particle/infested_leaves3"));
      INFESTED_LEAF[3] = map.addSprite(new ResourceLocation("srparasites:particle/infested_leaves4"));
      KIRIN_WARNING = map.addSprite(new ResourceLocation("srparasites:particle/kirin_warning"));
   }

   public static TextureAtlasSprite randomInfestedLeaf(Random rand) {
      return INFESTED_LEAF[rand.nextInt(INFESTED_LEAF.length)];
   }

   public static void spawnKirinWarning(World world, double x, double y, double z, float sizeBlocks, float yawRad, int maxAgeTicks) {
      if (world.isClientSide) {
         Particle p = new ParticleKirinWarning(world, x, y, z, sizeBlocks, yawRad, maxAgeTicks);
         Minecraft.getInstance().particleEngine.add(p);
      }
   }
}
