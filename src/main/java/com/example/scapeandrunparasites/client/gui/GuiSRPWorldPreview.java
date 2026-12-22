package com.example.scapeandrunparasites.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.util.ResourceLocation;

public class GuiSRPWorldPreview extends AbstractGui {
   private static final ResourceLocation EARTH_EASY = new ResourceLocation("srparasites", "textures/gui/worldsettings/earth_easy.png");
   private static final ResourceLocation EARTH_NORMAL = new ResourceLocation("srparasites", "textures/gui/worldsettings/earth_normal.png");
   private static final ResourceLocation EARTH_HARD = new ResourceLocation("srparasites", "textures/gui/worldsettings/earth_hard.png");
   private static final ResourceLocation EARTH_IMPOSSIBLE = new ResourceLocation("srparasites", "textures/gui/worldsettings/earth_impossible.png");
   private static final ResourceLocation MOON = new ResourceLocation("srparasites", "textures/gui/worldsettings/moon.png");
   private static final ResourceLocation METEOR = new ResourceLocation("srparasites", "textures/gui/worldsettings/meteor_orbit.png");
   private static final ResourceLocation EARTH_COLD = new ResourceLocation("srparasites", "textures/gui/worldsettings/earth_cold.png");
   private static final ResourceLocation EARTH_WARM = new ResourceLocation("srparasites", "textures/gui/worldsettings/earth_warm.png");
   private static final Random RAND = new Random(923847L);

   public static void draw(Minecraft mc, int x, int y, int width, int height, int difficulty, boolean meteorEnabled, int starType, float partialTicks) {
      long timeMs = net.minecraft.util.Util.getMillis();
      float time = (float)timeMs / 1000.0F;
      RenderSystem.pushMatrix();
      RenderSystem.disableLighting();
      RenderSystem.enableBlend();
      RenderSystem.enableAlphaTest();
      RenderSystem.blendFuncSeparate(770, 771, 1, 771);
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      fill(x, y, x + width, y + height, -16513262);
      fill(x - 1, y - 1, x + width + 1, y, -11511957);
      fill(x - 1, y + height, x + width + 1, y + height + 1, -15394525);
      fill(x - 1, y, x, y + height, -11511957);
      fill(x + width, y, x + width + 1, y + height, -15394525);
      enableScissor(mc, x, y, width, height);
      drawStars(x, y, width, height, time);
      drawPlanetSystem(mc, x, y, width, height, difficulty, meteorEnabled, starType, time, partialTicks);
      GL11.glDisable(3089);
      RenderSystem.disableBlend();
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.popMatrix();
   }

   private static void drawStars(int x, int y, int width, int height, float time) {
      RAND.setSeed(923847L);

      for(int i = 0; i < 70; ++i) {
         int baseX = RAND.nextInt(Math.max(1, width));
         int baseY = RAND.nextInt(Math.max(1, height));
         float depth = 0.35F + RAND.nextFloat() * 0.65F;
         float speed = 0.05F + depth * 0.18F;
         float phase = RAND.nextFloat() * ((float)Math.PI * 2F);
         boolean big = RAND.nextInt(12) == 0;
         int brightness = 185 + RAND.nextInt(45);
         float twinkle = 0.6F + 0.4F * (float)Math.sin((double)(time * (0.2F + depth * 0.18F) + phase));
         int alpha = (int)(6.0F + depth * 12.0F + twinkle * 14.0F);
         int sx = x + wrap((int)((float)baseX - time * speed * 3.0F), width);
         int sy = y + baseY;
         drawPrettyStar(sx, sy, brightness, alpha, big);
      }

      for(int i = 0; i < 3; ++i) {
         int baseX = RAND.nextInt(Math.max(1, width));
         int baseY = RAND.nextInt(Math.max(1, height));
         float speed = 0.2F + RAND.nextFloat() * 0.15F;
         int sx = x + wrap((int)((float)baseX - time * speed * 4.0F), width);
         int sy = y + baseY;
         int alpha = 4 + RAND.nextInt(4);
         int len = 6 + RAND.nextInt(5);
         fill(sx - len / 2, sy, sx + len / 2, sy + 1, argb(alpha, 190, 205, 235));
      }

   }

   private static void drawPrettyStar(int x, int y, int brightness, int alpha, boolean big) {
      int outerAlpha = Math.max(2, alpha / 6);
      int glowAlpha = Math.max(4, alpha / 3);
      int coreAlpha = Math.min(255, alpha);
      int outer = argb(outerAlpha, brightness, brightness, 255);
      int glow = argb(glowAlpha, brightness, brightness, 255);
      int core = argb(coreAlpha, 255, 255, 255);
      fill(x - 1, y, x + 2, y + 1, outer);
      fill(x, y - 1, x + 1, y + 2, outer);
      if (big) {
         fill(x - 1, y - 1, x + 2, y + 2, glow);
      }

      fill(x, y, x + 1, y + 1, core);
   }

   private static void drawTexturedWithAlpha(Minecraft mc, ResourceLocation tex, int x, int y, int w, int h, float alpha) {
      mc.getInstance().bind(tex);
      RenderSystem.disableAlphaTest();
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(770, 771, 1, 771);
      GL11.glTexParameteri(3553, 10241, 9728);
      GL11.glTexParameteri(3553, 10240, 9728);
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, alpha);
      blit(x, y, 0.0F, 0.0F, w, h, (float)w, (float)h);
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.enableAlphaTest();
   }

   private static void drawTexturedWithAlphaRotated(Minecraft mc, ResourceLocation tex, float centerX, float centerY, int w, int h, float alpha, float angleDeg) {
      mc.getInstance().bind(tex);
      RenderSystem.pushMatrix();
      RenderSystem.translatef(centerX, centerY, 0.0F);
      RenderSystem.rotatef(angleDeg, 0.0F, 0.0F, 1.0F);
      RenderSystem.translatef((float)(-w) / 2.0F, (float)(-h) / 2.0F, 0.0F);
      RenderSystem.disableAlphaTest();
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(770, 771, 1, 771);
      GL11.glTexParameteri(3553, 10241, 9728);
      GL11.glTexParameteri(3553, 10240, 9728);
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, alpha);
      blit(0, 0, 0.0F, 0.0F, w, h, (float)w, (float)h);
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.enableAlphaTest();
      RenderSystem.popMatrix();
   }

   private static int argb(int a, int r, int g, int b) {
      a = clamp(a);
      r = clamp(r);
      g = clamp(g);
      b = clamp(b);
      return a << 24 | r << 16 | g << 8 | b;
   }

   private static int clamp(int v) {
      if (v < 0) {
         return 0;
      } else {
         return v > 255 ? 255 : v;
      }
   }

   private static void drawPlanetSystem(Minecraft mc, int x, int y, int width, int height, int difficulty, boolean meteorEnabled, int starType, float time, float partialTicks) {
      float cx = (float)x + (float)width / 2.0F;
      float cy = (float)y + (float)height / 2.0F + 4.0F;
      int earthSize = Math.min(width, height) / 2;
      earthSize = Math.max(44, Math.min(earthSize, 70));
      ResourceLocation earth = getEarthTexture(difficulty, starType);
      drawTexturedWithAlpha(mc, earth, (int)(cx - (float)earthSize / 2.0F), (int)(cy - (float)earthSize / 2.0F), earthSize, earthSize, 0.96F);
      float moonAngle = time * 0.65F;
      float moonOrbitX = (float)earthSize / 2.0F + 22.0F;
      float moonOrbitY = (float)earthSize / 3.0F + 12.0F;
      float moonX = cx + (float)Math.cos((double)moonAngle) * moonOrbitX;
      float moonY = cy + (float)Math.sin((double)moonAngle) * moonOrbitY;
      int moonSize = Math.max(10, earthSize / 5);
      float moonRotationDeg = (float)Math.toDegrees(Math.atan2((double)(cy - moonY), (double)(cx - moonX)));
      drawTexturedWithAlphaRotated(mc, MOON, moonX, moonY, moonSize, moonSize, 0.82F, moonRotationDeg);
      if (meteorEnabled) {
         float meteorAngle = time * -1.15F + 1.7F;
         float meteorOrbitX = (float)earthSize / 2.0F + 34.0F;
         float meteorOrbitY = (float)earthSize / 3.0F + 20.0F;
         float meteorX = cx + (float)Math.cos((double)meteorAngle) * meteorOrbitX;
         float meteorY = cy + (float)Math.sin((double)meteorAngle) * meteorOrbitY;
         int meteorSize = Math.max(8, earthSize / 7);
         float meteorRotationDeg = (float)Math.toDegrees(Math.atan2((double)(cy - meteorY), (double)(cx - meteorX)));
         drawTexturedWithAlphaRotated(mc, METEOR, meteorX, meteorY, meteorSize, meteorSize, 0.72F, meteorRotationDeg);
      }

   }

   private static ResourceLocation getEarthTexture(int difficulty, int starType) {
      if (starType == 1) {
         return EARTH_COLD;
      } else if (starType == 2) {
         return EARTH_WARM;
      } else {
         switch (difficulty) {
            case 0:
               return EARTH_EASY;
            case 1:
            default:
               return EARTH_NORMAL;
            case 2:
               return EARTH_HARD;
            case 3:
               return EARTH_IMPOSSIBLE;
         }
      }
   }

   private static int wrap(int value, int max) {
      if (max <= 0) {
         return 0;
      } else {
         value %= max;
         if (value < 0) {
            value += max;
         }

         return value;
      }
   }

   private static void enableScissor(Minecraft mc, int x, int y, int width, int height) {
      MainWindow scaled = mc.getWindow();
      int scale = scaled.getGuiScale();
      int scissorX = x * scale;
      int scissorY = mc.getWindow().getScreenHeight() - (y + height) * scale;
      int scissorW = width * scale;
      int scissorH = height * scale;
      GL11.glEnable(3089);
      GL11.glScissor(scissorX, scissorY, scissorW, scissorH);
   }
}
