package com.example.scapeandrunparasites.client.renderer.entity.projectile;

import com.example.scapeandrunparasites.entity.projectile.EntityProjectileKirinSlash;
import com.mojang.blaze3d.systems.RenderSystem;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;

public class RenderKirinSlash extends Render<EntityProjectileKirinSlash> {
   public RenderKirinSlash(EntityRendererManager renderManager) {
      super(renderManager);
      this.shadowRadius = 0.0F;
   }

   public void doRender(EntityProjectileKirinSlash entity, double x, double y, double z, float entityYaw, float partialTicks) {
      float visibleAge = (float)entity.tickCount + partialTicks - (float)entity.getDelayTicks();
      if (!(visibleAge <= 0.0F)) {
         float life = Math.max(1.0F, (float)entity.getLife());
         float growth = entity.getGrowth(partialTicks);
         if (!(growth <= 0.0F)) {
            float fadeInTicks = 5.0F;
            float fadeOutTicks = 18.0F;
            float fadeIn = Math.min(visibleAge / fadeInTicks, 1.0F);
            float fadeOut = 1.0F;
            if (visibleAge > life - fadeOutTicks) {
               fadeOut = 1.0F - Math.min((visibleAge - (life - fadeOutTicks)) / fadeOutTicks, 1.0F);
            }

            float alphaBase = Math.max(0.0F, Math.min(fadeIn, fadeOut));
            float hitPopScale = 1.0F;
            float hitPopWidthScale = 1.0F;
            float hitPopAlphaBoost = 1.0F;
            if (entity.isHitPopping()) {
               float p = Math.min(((float)entity.getHitPopAge() + partialTicks) / Math.max(1.0F, (float)entity.getHitPopTicks()), 1.0F);
               hitPopScale = 1.0F - p * 0.82F;
               hitPopWidthScale = 1.0F - p * 0.92F;
               float flash = 1.0F - Math.abs(p - 0.18F) / 0.18F;
               flash = Math.max(0.0F, Math.min(flash, 1.0F));
               hitPopAlphaBoost = (1.0F - p) * (1.0F + flash * 1.8F);
            }

            if (entity.isFading()) {
               alphaBase *= 0.35F;
            }

            alphaBase *= hitPopAlphaBoost;
            if (!(alphaBase <= 0.01F) && !(hitPopScale <= 0.02F) && !(hitPopWidthScale <= 0.02F)) {
               float length = entity.getSlashLength() * growth * hitPopScale;
               float r = 0.42F;
               float g = 0.86F;
               float b = 1.0F;
               RenderSystem.pushMatrix();
               RenderSystem.translatef((float)x, (float)y, (float)z);
               RenderSystem.disableLighting();
               RenderSystem.disableAlphaTest();
               RenderSystem.disableTexture();
               RenderSystem.enableBlend();
               RenderSystem.disableCull();
               RenderSystem.depthMask(false);
               RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
               RenderSystem.rotatef(entity.getSlashYaw(), 0.0F, 1.0F, 0.0F);
               RenderSystem.rotatef(entity.getSlashPitch(), 1.0F, 0.0F, 0.0F);
               RenderSystem.rotatef(entity.getSlashRoll(), 0.0F, 0.0F, 1.0F);
               this.drawForwardCrossSlash(0.52F * hitPopWidthScale, length, r, g, b, 0.13F * alphaBase);
               this.drawForwardCrossSlash(0.2F * hitPopWidthScale, length, r, g, b, 0.42F * alphaBase);
               this.drawForwardCrossSlash(0.055F * hitPopWidthScale, length, 1.0F, 1.0F, 1.0F, 0.9F * alphaBase);
               RenderSystem.depthMask(true);
               RenderSystem.enableCull();
               RenderSystem.disableBlend();
               RenderSystem.enableTexture();
               RenderSystem.enableAlphaTest();
               RenderSystem.enableLighting();
               RenderSystem.popMatrix();
               super.render(entity, x, y, z, entityYaw, partialTicks);
            }
         }
      }
   }

   private void drawForwardCrossSlash(float width, float length, float r, float g, float b, float alpha) {
      this.drawForwardPlaneX(width, length, r, g, b, alpha);
      this.drawForwardPlaneY(width, length, r, g, b, alpha);
   }

   private void drawForwardPlaneX(float width, float length, float r, float g, float b, float alpha) {
      float halfW = width * 0.5F;
      int segments = 18;
      Tessellator tessellator = Tessellator.last();
      BufferBuilder buffer = tessellator.getBuilder();
      buffer.begin(7, DefaultVertexFormats.POSITION_COLOR);

      for(int i = 0; i < segments; ++i) {
         float t0 = (float)i / (float)segments;
         float t1 = (float)(i + 1) / (float)segments;
         float z0 = length * t0;
         float z1 = length * t1;
         float a0 = alpha * this.getBeamEdgeFade(t0);
         float a1 = alpha * this.getBeamEdgeFade(t1);
         buffer.vertex((double)(-halfW), (double)0.0F, (double)z0).color(r, g, b, a0).endVertex();
         buffer.vertex((double)halfW, (double)0.0F, (double)z0).color(r, g, b, a0).endVertex();
         buffer.vertex((double)halfW, (double)0.0F, (double)z1).color(r, g, b, a1).endVertex();
         buffer.vertex((double)(-halfW), (double)0.0F, (double)z1).color(r, g, b, a1).endVertex();
      }

      tessellator.end();
   }

   private void drawForwardPlaneY(float width, float length, float r, float g, float b, float alpha) {
      float halfW = width * 0.5F;
      int segments = 18;
      Tessellator tessellator = Tessellator.last();
      BufferBuilder buffer = tessellator.getBuilder();
      buffer.begin(7, DefaultVertexFormats.POSITION_COLOR);

      for(int i = 0; i < segments; ++i) {
         float t0 = (float)i / (float)segments;
         float t1 = (float)(i + 1) / (float)segments;
         float z0 = length * t0;
         float z1 = length * t1;
         float a0 = alpha * this.getBeamEdgeFade(t0);
         float a1 = alpha * this.getBeamEdgeFade(t1);
         buffer.vertex((double)0.0F, (double)(-halfW), (double)z0).color(r, g, b, a0).endVertex();
         buffer.vertex((double)0.0F, (double)halfW, (double)z0).color(r, g, b, a0).endVertex();
         buffer.vertex((double)0.0F, (double)halfW, (double)z1).color(r, g, b, a1).endVertex();
         buffer.vertex((double)0.0F, (double)(-halfW), (double)z1).color(r, g, b, a1).endVertex();
      }

      tessellator.end();
   }

   private float getBeamEdgeFade(float t) {
      float edgeFade = Math.min(t, 1.0F - t) * 2.0F;
      edgeFade = edgeFade * edgeFade * (3.0F - 2.0F * edgeFade);
      return Math.max(0.0F, Math.min(edgeFade, 1.0F));
   }

   @Nullable
   protected ResourceLocation getEntityTexture(EntityProjectileKirinSlash entity) {
      return null;
   }
}
