package com.example.scapeandrunparasites.client.celestial;

import com.example.scapeandrunparasites.bestiary.cap.BestiaryCapability;
import com.example.scapeandrunparasites.bestiary.cap.IBestiaryProgress;
import com.example.scapeandrunparasites.bestiary.net.BestiaryNetwork;
import com.example.scapeandrunparasites.bestiary.net.PacketBestiarySeenCelestial;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites",
   value = {Dist.CLIENT}
)
public final class CelestialSkyRenderer {
   private static final double SKY_RADIUS = (double)180.0F;
   private static final float ORBIT_PERIOD_TICKS = 12000.0F;
   private static final boolean DEBUG = false;
   private static boolean warnedOptifineDarkDays = false;
   private static final Map<String, Long> ORBIT_STARTS = new HashMap();
   private static long lastDayTime = 0L;
   private static final Set<String> SENT = new HashSet();

   private CelestialSkyRenderer() {
   }

   private static boolean hasFieldGuide(PlayerEntity p) {
      if (p == null) {
         return false;
      } else {
         Item guide = SRPItems.SRP_FIELD_GUIDE.get();

         for(ItemStack st : p.inventory.items) {
            if (!st.isEmpty() && st.getItem() == guide) {
               return true;
            }
         }

         for(ItemStack st : p.inventory.field_184439_c) {
            if (!st.isEmpty() && st.getItem() == guide) {
               return true;
            }
         }

         return false;
      }
   }

   private static void recordSeenOnce(Minecraft mc, String id) {
      if (id != null) {
         if (mc != null && mc.player != null) {
            if (hasFieldGuide(mc.player)) {
               IBestiaryProgress prog = (IBestiaryProgress)mc.player.getCapability(BestiaryCapability.CAP, (Direction)null);
               if (prog == null || !prog.hasSeenCelestial(id)) {
                  if (!SENT.contains(id)) {
                     SENT.add(id);
                     BestiaryNetwork.CH.sendToServer(new PacketBestiarySeenCelestial(id));
                  }
               }
            }
         }
      }
   }

   public static void clearSeenCacheClient() {
      SENT.clear();
   }

   private static Vector3d dirFromYawPitch(float yawDeg, float pitchDeg) {
      float yaw = (float)Math.toRadians((double)yawDeg);
      float pitch = (float)Math.toRadians((double)pitchDeg);
      float x = -MathHelper.sin(yaw) * MathHelper.cos(pitch);
      float y = MathHelper.sin(pitch);
      float z = MathHelper.cos(yaw) * MathHelper.cos(pitch);
      return new Vector3d((double)x, (double)y, (double)z);
   }

   private static float getCelestialMovementSpeedMultiplier() {
      return MathHelper.clamp((float)SRPConfigWorld.celestialMovementSpeedMultiplier, 0.01F, 100.0F);
   }

   @SubscribeEvent
   public static void onRenderWorldLast(RenderWorldLastEvent e) {
      if (SRPConfigWorld.enableCelestialObjects) {
         Minecraft mc = Minecraft.getInstance();
         World world = mc.level;
         PlayerEntity player = mc.player;
         if (world != null && player != null) {
            if (world.dimensionType().natural()) {
               float partialTicks = e.getPartialTicks();
               long totalTime = world.getGameTime();
               long dayTime = totalTime % 24000L;
               if (BlackSkyClient.isBlackSkyActive()) {
                  recordSeenOnce(mc, "dark_days");
                  if (!isSRPDarkDaysShaderPackActive()) {
                     if (isOptifineInstalled()) {
                        if (!warnedOptifineDarkDays && mc.player != null) {
                           TranslationTextComponent msg = new TranslationTextComponent("message.srparasites.dark_days.optifine_visuals_disabled", new Object[0]);
                           msg.func_150256_b().func_150238_a(TextFormatting.DARK_PURPLE);
                           mc.player.sendFailure(msg);
                           warnedOptifineDarkDays = true;
                        }

                     } else {
                        renderBlackSkyDome(mc);
                     }
                  }
               } else {
                  warnedOptifineDarkDays = false;
                  if (dayTime < lastDayTime) {
                     ORBIT_STARTS.clear();
                  }

                  lastDayTime = dayTime;
                  int dim = SRPSaveData.getDimId(world);
                  int phase = CelestialPhaseClient.getPhase(dim);
                  float celestialAngle = world.func_72826_c(partialTicks);
                  float starBrightness = world.func_72880_h(partialTicks);
                  if (!(starBrightness <= 0.0F)) {
                     float rainStrength = world.func_72867_j(partialTicks);
                     if (!(rainStrength > 0.0F) && !world.func_72911_I()) {
                        double camX = mc.func_175598_ae().field_78730_l;
                        double camY = mc.func_175598_ae().field_78731_m;
                        double camZ = mc.func_175598_ae().field_78728_n;
                        long worldTime = world.getGameTime();
                        float movementSpeed = getCelestialMovementSpeedMultiplier();
                        double motionTime = (double)(((float)worldTime + partialTicks) * movementSpeed);
                        RenderSystem.pushMatrix();

                        try {
                           RenderSystem.disableLighting();
                           RenderSystem.disableCull();
                           RenderSystem.enableBlend();
                           RenderSystem.blendFuncSeparate(770, 771, 1, 0);
                           RenderSystem.enableAlphaTest();
                           RenderSystem.alphaFunc(516, 0.1F);
                           RenderSystem.enableDepthTest();
                           RenderSystem.depthMask(false);
                           RenderSystem.depthFunc(515);
                           RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);

                           for(CelestialObjectDefinition def : CelestialObjectRegistry.getObjects()) {
                              boolean isForced = CelestialPhaseClient.isForcedTonight(dim, def.id);
                              if ((isForced || def.isPhaseAllowed(phase)) && (isForced || CelestialPhaseClient.isActiveTonight(dim, def.id))) {
                                 recordSeenOnce(mc, def.id);
                                 float yawDeg = def.yawDeg;
                                 float pitchDeg = def.pitchDeg;
                                 float period = def.orbitPeriodTicks > 0.0F ? def.orbitPeriodTicks : 12000.0F;
                                 if (def.orbitPath != CelestialObjectDefinition.OrbitPath.NONE) {
                                    String orbitKey = SRPSaveData.getDimId(world) + ":" + def.id;
                                    float t;
                                    if (def.oneShotOrbit) {
                                       long startTime = (Long)ORBIT_STARTS.computeIfAbsent(orbitKey, (k) -> worldTime);
                                       t = (float)((double)(((float)(worldTime - startTime) + partialTicks) * movementSpeed) / (double)period);
                                       if (t >= 1.0F) {
                                          continue;
                                       }
                                    } else {
                                       t = (float)(motionTime % (double)period / (double)period);
                                    }

                                    switch (def.orbitPath) {
                                       case RING:
                                          yawDeg = def.yawDeg + def.orbitYawRangeDeg * t;
                                          pitchDeg = def.orbitPitchMinDeg;
                                          break;
                                       case ARC:
                                          yawDeg = def.yawDeg + def.orbitYawRangeDeg * t;
                                          float arc = (float)Math.sin(Math.PI * (double)t);
                                          pitchDeg = def.orbitPitchMinDeg + (def.orbitPitchMaxDeg - def.orbitPitchMinDeg) * arc;
                                    }
                                 } else if (def.fastStreak) {
                                    float t = (float)(motionTime % (double)12000.0F / (double)12000.0F);
                                    yawDeg += t * 360.0F;
                                 }

                                 if (def.followsStars) {
                                    float starAngleDeg = celestialAngle * 360.0F;
                                    yawDeg += starAngleDeg;
                                 }

                                 if (def.rotationSpeedDeg != 0.0F) {
                                    float spin = (float)(motionTime / (double)20.0F * (double)def.rotationSpeedDeg);
                                    yawDeg += spin;
                                 }

                                 Vector3d dir = dirFromYawPitch(yawDeg, pitchDeg);
                                 double wx = camX + dir.x * (double)180.0F;
                                 double wy = camY + dir.y * (double)180.0F;
                                 double wz = camZ + dir.z * (double)180.0F;
                                 mc.getInstance().bind(def.texture);
                                 float u0 = 0.0F;
                                 float u1 = 1.0F;
                                 float v0 = 0.0F;
                                 float v1 = 1.0F;
                                 if (def.animated && def.frameCount > 1) {
                                    int frame = (int)(worldTime / (long)def.frameTimeTicks % (long)def.frameCount);
                                    float frameH = 1.0F / (float)def.frameCount;
                                    v0 = (float)frame * frameH;
                                    v1 = v0 + frameH;
                                 }

                                 float alpha = MathHelper.clamp(def.baseOpacity * starBrightness, 0.0F, 1.0F);
                                 if (!(alpha <= 0.001F)) {
                                    float size = def.size;
                                    Vector3d worldUp = new Vector3d((double)0.0F, (double)1.0F, (double)0.0F);
                                    Vector3d side = worldUp.cross(dir);
                                    if (side.func_189985_c() < 1.0E-4) {
                                       worldUp = new Vector3d((double)0.0F, (double)0.0F, (double)1.0F);
                                       side = worldUp.cross(dir);
                                    }

                                    side = side.normalize();
                                    Vector3d upVec = dir.cross(side).normalize();
                                    double half = (double)size;
                                    Vector3d center = new Vector3d(wx, wy, wz);
                                    Vector3d p0 = center.add(side.scale(-half)).add(upVec.scale(-half));
                                    Vector3d p1 = center.add(side.scale(half)).add(upVec.scale(-half));
                                    Vector3d p2 = center.add(side.scale(half)).add(upVec.scale(half));
                                    Vector3d p3 = center.add(side.scale(-half)).add(upVec.scale(half));
                                    RenderSystem.color4f(1.0F, 1.0F, 1.0F, alpha);
                                    Tessellator tess = Tessellator.last();
                                    BufferBuilder buf = tess.getBuilder();
                                    float prevLmX = OpenGlHelper.lastBrightnessX;
                                    float prevLmY = OpenGlHelper.lastBrightnessY;
                                    OpenGlHelper.func_77475_a(33985, 240.0F, 240.0F);
                                    RenderSystem.disableAlphaTest();
                                    buf.begin(7, DefaultVertexFormats.POSITION_TEX);
                                    buf.vertex(p0.x - camX, p0.y - camY, p0.z - camZ).uv((double)u0, (double)v1).endVertex();
                                    buf.vertex(p1.x - camX, p1.y - camY, p1.z - camZ).uv((double)u1, (double)v1).endVertex();
                                    buf.vertex(p2.x - camX, p2.y - camY, p2.z - camZ).uv((double)u1, (double)v0).endVertex();
                                    buf.vertex(p3.x - camX, p3.y - camY, p3.z - camZ).uv((double)u0, (double)v0).endVertex();
                                    tess.end();
                                    RenderSystem.enableAlphaTest();
                                    RenderSystem.alphaFunc(516, 0.1F);
                                    OpenGlHelper.func_77475_a(33985, prevLmX, prevLmY);
                                    RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                                    RenderSystem.enableBlend();
                                    RenderSystem.blendFuncSeparate(770, 771, 1, 0);
                                    RenderSystem.enableDepthTest();
                                    RenderSystem.depthMask(false);
                                    RenderSystem.depthFunc(515);
                                    RenderSystem.disableCull();
                                    RenderSystem.disableLighting();
                                 }
                              }
                           }
                        } finally {
                           RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                           RenderSystem.enableAlphaTest();
                           RenderSystem.alphaFunc(516, 0.1F);
                           RenderSystem.disableBlend();
                           RenderSystem.blendFuncSeparate(1, 0, 1, 0);
                           RenderSystem.enableDepthTest();
                           RenderSystem.depthMask(true);
                           RenderSystem.depthFunc(515);
                           RenderSystem.enableCull();
                           RenderSystem.enableLighting();
                           RenderSystem.popMatrix();
                        }

                     }
                  }
               }
            }
         }
      }
   }

   private static boolean isOptifineInstalled() {
      try {
         Class.forName("net.optifine.Config");
         return true;
      } catch (Throwable var4) {
         try {
            Class.forName("optifine.Config");
            return true;
         } catch (Throwable var3) {
            try {
               Class.forName("optifine.OptiFineClassTransformer");
               return true;
            } catch (Throwable var2) {
               try {
                  Class.forName("net.optifine.shaders.Shaders");
                  return true;
               } catch (Throwable var1) {
                  return false;
               }
            }
         }
      }
   }

   public static boolean isSRPDarkDaysShaderPackActive() {
      try {
         Class<?> shaders = Class.forName("net.optifine.shaders.Shaders");
         Object v = shaders.getField("currentShaderName").get((Object)null);
         if (v instanceof String) {
            String s = ((String)v).toLowerCase(Locale.ROOT);
            return s.contains("srp_darkdays_lite") || s.contains("srp darkdays lite") || s.contains("srp_dark_days_lite") || s.contains("srp dark days lite") || s.contains("srp_darkdays") || s.contains("srp darkdays");
         }
      } catch (Throwable var3) {
      }

      return false;
   }

   private static void renderBlackSkyDome(Minecraft mc) {
      RenderSystem.pushMatrix();

      try {
         RenderSystem.disableTexture();
         RenderSystem.disableLighting();
         RenderSystem.disableCull();
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.depthFunc(515);
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(770, 771, 1, 0);
         RenderSystem.color4f(0.0F, 0.0F, 0.0F, 0.9F);
         Tessellator tess = Tessellator.last();
         BufferBuilder buf = tess.getBuilder();
         float renderDistanceBlocks = (float)mc.options.field_151451_c * 16.0F;
         float r = renderDistanceBlocks - 12.0F;
         if (r < 24.0F) {
            r = 24.0F;
         }

         if (r > 180.0F) {
            r = 180.0F;
         }

         buf.begin(7, DefaultVertexFormats.POSITION);
         buf.vertex((double)(-r), (double)(-r), (double)(-r)).endVertex();
         buf.vertex((double)r, (double)(-r), (double)(-r)).endVertex();
         buf.vertex((double)r, (double)r, (double)(-r)).endVertex();
         buf.vertex((double)(-r), (double)r, (double)(-r)).endVertex();
         buf.vertex((double)r, (double)(-r), (double)r).endVertex();
         buf.vertex((double)(-r), (double)(-r), (double)r).endVertex();
         buf.vertex((double)(-r), (double)r, (double)r).endVertex();
         buf.vertex((double)r, (double)r, (double)r).endVertex();
         buf.vertex((double)(-r), (double)(-r), (double)r).endVertex();
         buf.vertex((double)(-r), (double)(-r), (double)(-r)).endVertex();
         buf.vertex((double)(-r), (double)r, (double)(-r)).endVertex();
         buf.vertex((double)(-r), (double)r, (double)r).endVertex();
         buf.vertex((double)r, (double)(-r), (double)(-r)).endVertex();
         buf.vertex((double)r, (double)(-r), (double)r).endVertex();
         buf.vertex((double)r, (double)r, (double)r).endVertex();
         buf.vertex((double)r, (double)r, (double)(-r)).endVertex();
         buf.vertex((double)(-r), (double)r, (double)(-r)).endVertex();
         buf.vertex((double)r, (double)r, (double)(-r)).endVertex();
         buf.vertex((double)r, (double)r, (double)r).endVertex();
         buf.vertex((double)(-r), (double)r, (double)r).endVertex();
         tess.end();
      } finally {
         RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.depthMask(true);
         RenderSystem.depthFunc(515);
         RenderSystem.enableDepthTest();
         RenderSystem.disableBlend();
         RenderSystem.enableCull();
         RenderSystem.enableLighting();
         RenderSystem.enableTexture();
         RenderSystem.popMatrix();
      }

   }
}
