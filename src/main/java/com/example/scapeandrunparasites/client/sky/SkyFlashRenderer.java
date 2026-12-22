package com.example.scapeandrunparasites.client.sky;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites",
   value = {Dist.CLIENT}
)
public final class SkyFlashRenderer {
   private static final ResourceLocation TEX = new ResourceLocation("srparasites:textures/entity/monster/sky_flash.png");
   private static final List<Flash> FLASHES = new ArrayList();

   public static void trigger(int durationTicks, double span, double altitude) {
      trigger(durationTicks, span, altitude, -15.0F);
   }

   public static void trigger(int durationTicks, double span, double altitude, float bankDeg) {
      triggerOffset(durationTicks, span, altitude, bankDeg, (double)0.0F, (double)0.0F, (double)0.0F);
   }

   public static void triggerOffset(int durationTicks, double span, double altitude, float bankDeg, double yawOffsetDeg, double forwardOffset, double lateralOffset) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null && mc.player != null) {
         Vector3d cam = new Vector3d(mc.player.getX(), mc.player.getY(), mc.player.getZ());
         Vector3d look = mc.player.getViewVector(1.0F).normalize();
         Vector3d upW = new Vector3d((double)0.0F, (double)1.0F, (double)0.0F);
         Vector3d right = upW.cross(look).normalize();
         if (right.func_189985_c() < 1.0E-6) {
            right = new Vector3d((double)1.0F, (double)0.0F, (double)0.0F);
         }

         Vector3d lookR = rotateYaw(look, yawOffsetDeg);
         Vector3d rightR = rotateYaw(right, yawOffsetDeg);
         double forwardDist = (double)260.0F + forwardOffset;
         Vector3d center = cam.add(lookR.scale(forwardDist)).add((double)0.0F, altitude, (double)0.0F).add(rightR.scale(lateralOffset));
         Vector3d start = center.subtract(rightR.scale(span * (double)0.5F));
         Vector3d end = center.add(rightR.scale(span * (double)0.5F));
         FLASHES.add(new Flash((double)mc.level.getGameTime(), (double)durationTicks, start, end, bankDeg));
      }
   }

   private static Vector3d rotateYaw(Vector3d v, double deg) {
      double r = Math.toRadians(deg);
      double c = Math.cos(r);
      double s = Math.sin(r);
      return new Vector3d(v.x * c - v.z * s, v.y, v.x * s + v.z * c);
   }

   @SubscribeEvent
   public static void onRenderWorld(RenderWorldLastEvent e) {
      if (!FLASHES.isEmpty()) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level == null) {
            FLASHES.clear();
         } else {
            double camX = mc.func_175598_ae().field_78730_l;
            double camY = mc.func_175598_ae().field_78731_m;
            double camZ = mc.func_175598_ae().field_78728_n;
            RenderSystem.pushMatrix();
            RenderSystem.disableLighting();
            RenderSystem.disableCull();
            RenderSystem.enableBlend();
            RenderSystem.func_179112_b(770, 1);
            mc.getInstance().bind(TEX);
            float pt = e.getPartialTicks();
            Iterator<Flash> it = FLASHES.iterator();

            while(it.hasNext()) {
               Flash f = (Flash)it.next();
               double now = (double)((float)mc.level.getGameTime() + pt);
               float t = (float)((now - f.startTick) / f.durationTicks);
               if (t >= 1.0F) {
                  it.remove();
               } else if (!(t < 0.0F)) {
                  Vector3d pos = lerp(f.start, f.end, t);
                  Vector3d tangent = f.end.subtract(f.start).normalize();
                  Vector3d upW = new Vector3d((double)0.0F, (double)1.0F, (double)0.0F);
                  Vector3d n = upW.cross(tangent);
                  if (n.func_189985_c() < 1.0E-6) {
                     n = (new Vector3d((double)1.0F, (double)0.0F, (double)0.0F)).cross(tangent);
                  }

                  n = n.normalize();
                  Vector3d b = tangent.cross(n).normalize();
                  if (Math.abs(f.bankDeg) > 0.001F) {
                     double r = Math.toRadians((double)f.bankDeg);
                     double cs = Math.cos(r);
                     double sn = Math.sin(r);
                     Vector3d nR = n.scale(cs).add(b.scale(sn));
                     Vector3d bR = b.scale(cs).subtract(n.scale(sn));
                     n = nR;
                     b = bR;
                  }

                  float halfLen = 24.0F;
                  float halfThick = 6.0F;
                  int alpha = Math.max(0, Math.min(255, (int)(255.0F * (1.0F - t))));
                  drawRibbonQuad(pos, tangent, n, b, (double)0.0F, halfLen, halfThick, alpha, camX, camY, camZ);
                  drawRibbonQuad(pos, tangent, n, b, (double)60.0F, halfLen, halfThick, alpha, camX, camY, camZ);
                  drawRibbonQuad(pos, tangent, n, b, (double)120.0F, halfLen, halfThick, alpha, camX, camY, camZ);
               }
            }

            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
            RenderSystem.enableCull();
            RenderSystem.enableLighting();
            RenderSystem.enableDepthTest();
            RenderSystem.popMatrix();
         }
      }
   }

   private static void drawRibbonQuad(Vector3d pos, Vector3d tangent, Vector3d n, Vector3d b, double phiDeg, float halfLen, float halfThick, int alpha, double camX, double camY, double camZ) {
      double r = Math.toRadians(phiDeg);
      double cs = Math.cos(r);
      double sn = Math.sin(r);
      Vector3d u = n.scale(cs).add(b.scale(sn));
      Vector3d p0 = pos.add(tangent.scale((double)(-halfLen))).add(u.scale((double)(-halfThick)));
      Vector3d p1 = pos.add(tangent.scale((double)halfLen)).add(u.scale((double)(-halfThick)));
      Vector3d p2 = pos.add(tangent.scale((double)halfLen)).add(u.scale((double)halfThick));
      Vector3d p3 = pos.add(tangent.scale((double)(-halfLen))).add(u.scale((double)halfThick));
      Tessellator tess = Tessellator.last();
      BufferBuilder buf = tess.getBuilder();
      buf.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      buf.vertex(p0.x - camX, p0.y - camY, p0.z - camZ).uv((double)0.0F, (double)1.0F).color(255, 255, 255, alpha).endVertex();
      buf.vertex(p1.x - camX, p1.y - camY, p1.z - camZ).uv((double)1.0F, (double)1.0F).color(255, 255, 255, alpha).endVertex();
      buf.vertex(p2.x - camX, p2.y - camY, p2.z - camZ).uv((double)1.0F, (double)0.0F).color(255, 255, 255, alpha).endVertex();
      buf.vertex(p3.x - camX, p3.y - camY, p3.z - camZ).uv((double)0.0F, (double)0.0F).color(255, 255, 255, alpha).endVertex();
      tess.end();
   }

   private static Vector3d lerp(Vector3d a, Vector3d b, float t) {
      return a.scale((double)(1.0F - t)).add(b.scale((double)t));
   }

   private SkyFlashRenderer() {
   }

   private static final class Flash {
      final double startTick;
      final double durationTicks;
      final Vector3d start;
      final Vector3d end;
      final float bankDeg;

      Flash(double startTick, double durationTicks, Vector3d start, Vector3d end, float bankDeg) {
         this.startTick = startTick;
         this.durationTicks = durationTicks;
         this.start = start;
         this.end = end;
         this.bankDeg = bankDeg;
      }
   }
}
