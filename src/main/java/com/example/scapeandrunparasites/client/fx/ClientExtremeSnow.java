package com.example.scapeandrunparasites.client.fx;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites",
   value = {Dist.CLIENT}
)
public final class ClientExtremeSnow {
   private static boolean enabled = false;
   private static float intensity = 1.0F;
   private static boolean forceAnywhere = true;
   private static float windDeg = 30.0F;
   private static float windSpeed = 0.5F;
   private static double windX = (double)0.0F;
   private static double windZ = (double)0.0F;

   private ClientExtremeSnow() {
   }

   public static void setState(boolean on, float i, boolean any, float deg, float spd) {
      enabled = on;
      intensity = MathHelper.clamp(i, 0.0F, 1.0F);
      forceAnywhere = any;
      windDeg = deg % 360.0F;
      windSpeed = MathHelper.clamp(spd, 0.0F, 1.0F);
      double rad = Math.toRadians((double)windDeg);
      double base = 0.15 + 0.55 * (double)windSpeed;
      windX = Math.cos(rad) * base;
      windZ = Math.sin(rad) * base;
      Minecraft mc = Minecraft.getInstance();
      if (mc != null) {
         if (mc.field_71438_f != null) {
            mc.field_71438_f.func_72712_a();
         }

         if (mc.gameRenderer != null) {
            mc.gameRenderer.func_78464_a();
         }
      }

   }

   private static float exp2DensityFor(double targetBlocks) {
      double TH = 0.02;
      return (float)Math.min(0.999, Math.sqrt(Math.log((double)50.0F)) / Math.max(1.0E-6, targetBlocks));
   }

   @SubscribeEvent
   public static void onFogDensity(EntityViewRenderEvent.FogDensity e) {
      if (enabled) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null && mc.player != null) {
            if (isOutdoors(mc.level, mc.player)) {
               float d = exp2DensityFor((double)10.0F);
               e.setDensity(d);
               e.setCanceled(true);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onFogColors(EntityViewRenderEvent.FogColors e) {
      if (enabled) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null && mc.player != null) {
            if (isOutdoors(mc.level, mc.player)) {
               float push = 0.75F;
               e.setRed(e.getRed() * (1.0F - push) + push);
               e.setGreen(e.getGreen() * (1.0F - push) + push);
               e.setBlue(e.getBlue() * (1.0F - push) + push);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onClientTick(TickEvent.ClientTickEvent e) {
      if (enabled && e.phase == Phase.END) {
         Minecraft mc = Minecraft.getInstance();
         World w = mc.level;
         if (w != null) {
            EntityPlayerSP p = mc.player;
            if (p != null) {
               double radius = (double)12.0F;
               int setting = mc.options.field_74362_aa;
               double budget = setting == 2 ? (double)0.25F : (setting == 1 ? 0.55 : (double)1.0F);
               int base = 140 + (int)(360.0F * intensity);
               int count = (int)((double)base * 1.8 * budget);

               for(int i = 0; i < count; ++i) {
                  int x = (int)(p.getX() + w.random.nextGaussian() * radius);
                  int z = (int)(p.getZ() + w.random.nextGaussian() * radius);
                  BlockPos ground = w.func_175725_q(new BlockPos(x, (int)p.getY(), z));
                  if (w.canSeeSky(ground) && (forceAnywhere || w.func_175708_f(ground, false))) {
                     double spawnY = Math.max((double)(ground.getY() + 16 + w.random.nextInt(8)), p.getY() + (double)16.0F + (double)w.random.nextInt(8));
                     double sx = (double)x + (double)0.5F + (w.random.nextDouble() - (double)0.5F);
                     double sz = (double)z + (double)0.5F + (w.random.nextDouble() - (double)0.5F);
                     double jitter = 0.03;
                     double vx = windX + (w.random.nextDouble() - (double)0.5F) * jitter;
                     double vz = windZ + (w.random.nextDouble() - (double)0.5F) * jitter;
                     double vy = -0.22 - 0.06 * (double)intensity - w.random.nextDouble() * 0.04;
                     mc.particleEngine.add(new ParticleBlizzard(w, sx, spawnY, sz, vx, vy, vz, p));
                  }
               }

            }
         }
      }
   }

   private static float densityForVisibility(double targetBlocks) {
      double THRESHOLD = 0.02;
      double D = Math.sqrt(Math.log((double)50.0F)) / Math.max(1.0E-6, targetBlocks);
      return (float)MathHelper.clamp(D, (double)0.0F, (double)1.0F);
   }

   @SubscribeEvent
   public static void onRenderFog(EntityViewRenderEvent.RenderFogEvent e) {
      if (enabled) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null && mc.player != null) {
            if (isOutdoors(mc.level, mc.player)) {
               float d = exp2DensityFor((double)10.0F);
               RenderSystem.func_187430_a(FogMode.EXP2);
               RenderSystem.func_179095_a(d);
            }
         }
      }
   }

   private static boolean isOutdoors(World w, EntityPlayerSP p) {
      BlockPos[] samples = new BlockPos[]{new BlockPos(p.getX(), p.getY(), p.getZ()), new BlockPos(p.getX() + (double)4.0F, p.getY(), p.getZ()), new BlockPos(p.getX() - (double)4.0F, p.getY(), p.getZ()), new BlockPos(p.getX(), p.getY(), p.getZ() + (double)4.0F), new BlockPos(p.getX(), p.getY(), p.getZ() - (double)4.0F)};

      for(BlockPos s : samples) {
         BlockPos h = w.func_175725_q(s);
         if (w.canSeeSky(h)) {
            return true;
         }
      }

      return false;
   }
}
