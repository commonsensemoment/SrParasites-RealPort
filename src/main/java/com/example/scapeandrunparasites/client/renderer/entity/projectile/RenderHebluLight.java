package com.example.scapeandrunparasites.client.renderer.entity.projectile;

import com.example.scapeandrunparasites.entity.projectile.EntityProjectileHebluLight;
import com.mojang.blaze3d.systems.RenderSystem;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;

public class RenderHebluLight extends Render<EntityProjectileHebluLight> {
   private static final ResourceLocation TEXTURE = new ResourceLocation("srparasites", "textures/particle/arc_flash.png");
   private static final ResourceLocation TAIL_TEXTURE = new ResourceLocation("srparasites", "textures/particle/arc_flash_tail.png");

   public RenderHebluLight(EntityRendererManager renderManager) {
      super(renderManager);
      this.shadowRadius = 0.0F;
   }

   public void doRender(EntityProjectileHebluLight entity, double x, double y, double z, float entityYaw, float partialTicks) {
      double mx = entity.xd;
      double my = entity.yd;
      double mz = entity.zd;
      double speed = Math.sqrt(mx * mx + my * my + mz * mz);
      if (speed < 0.001) {
         speed = 0.001;
         mz = 0.001;
      }

      float yaw = (float)(Math.atan2(mx, mz) * (double)180.0F / Math.PI);
      float horizontal = (float)Math.sqrt(mx * mx + mz * mz);
      float pitch = (float)(-Math.atan2(my, (double)horizontal) * (double)180.0F / Math.PI);
      float width = 0.62F - (float)Math.min(speed * 0.045, 0.24);
      float coreWidth = 0.82F - (float)Math.min(speed * 0.05, 0.28);
      float backLength = 3.4F + (float)Math.min(speed * 3.4, (double)8.5F);
      float frontLength = 0.45F + (float)Math.min(speed * 0.28, 0.85);
      float r;
      float g;
      float b;
      if (entity.isParriedLight()) {
         r = 0.0F;
         g = 0.45F;
         b = 1.0F;
      } else {
         float danger = entity.getPlayerDangerColorAmount();
         r = 1.0F;
         g = 0.86F - danger * 0.86F;
         b = 0.42F - danger * 0.42F;
      }

      RenderSystem.pushMatrix();
      RenderSystem.translatef((float)x, (float)y, (float)z);
      RenderSystem.disableLighting();
      RenderSystem.enableBlend();
      RenderSystem.disableCull();
      RenderSystem.depthMask(false);
      RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
      RenderSystem.rotatef(yaw, 0.0F, 1.0F, 0.0F);
      RenderSystem.rotatef(pitch, 1.0F, 0.0F, 0.0F);
      this.entityTranslucent(TAIL_TEXTURE);
      this.drawCrossRibbon(width * 1.25F, frontLength, backLength, r, g, b, 0.3F);
      this.drawCrossRibbon(width * 0.72F, frontLength * 0.65F, backLength * 1.25F, r, g, b, 0.48F);
      this.drawCrossRibbon(width * 0.38F, frontLength * 0.45F, backLength * 1.55F, r, g, b, 0.78F);
      this.entityTranslucent(TEXTURE);
      this.drawCrossCore(coreWidth, 0.85F, r, g, b, 0.9F);
      RenderSystem.depthMask(true);
      RenderSystem.enableCull();
      RenderSystem.disableBlend();
      RenderSystem.enableLighting();
      RenderSystem.popMatrix();
      super.render(entity, x, y, z, entityYaw, partialTicks);
   }

   private void drawCrossRibbon(float width, float frontLength, float backLength, float r, float g, float b, float alpha) {
      this.drawRibbonPlaneX(width, frontLength, backLength, r, g, b, alpha);
      this.drawRibbonPlaneY(width, frontLength, backLength, r, g, b, alpha);
   }

   private void drawCrossCore(float width, float length, float r, float g, float b, float alpha) {
      this.drawRibbonPlaneX(width, length, length, r, g, b, alpha);
      this.drawRibbonPlaneY(width, length, length, r, g, b, alpha);
   }

   private void drawRibbonPlaneX(float width, float frontLength, float backLength, float r, float g, float b, float alpha) {
      float halfW = width * 0.5F;
      Tessellator tessellator = Tessellator.last();
      BufferBuilder buffer = tessellator.getBuilder();
      buffer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      buffer.vertex((double)(-halfW), (double)0.0F, (double)(-backLength)).uv((double)0.0F, (double)1.0F).color(r, g, b, 0.0F).endVertex();
      buffer.vertex((double)halfW, (double)0.0F, (double)(-backLength)).uv((double)1.0F, (double)1.0F).color(r, g, b, 0.0F).endVertex();
      buffer.vertex((double)halfW, (double)0.0F, (double)frontLength).uv((double)1.0F, (double)0.0F).color(r, g, b, alpha).endVertex();
      buffer.vertex((double)(-halfW), (double)0.0F, (double)frontLength).uv((double)0.0F, (double)0.0F).color(r, g, b, alpha).endVertex();
      tessellator.end();
   }

   private void drawRibbonPlaneY(float width, float frontLength, float backLength, float r, float g, float b, float alpha) {
      float halfW = width * 0.5F;
      Tessellator tessellator = Tessellator.last();
      BufferBuilder buffer = tessellator.getBuilder();
      buffer.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      buffer.vertex((double)0.0F, (double)(-halfW), (double)(-backLength)).uv((double)0.0F, (double)1.0F).color(r, g, b, 0.0F).endVertex();
      buffer.vertex((double)0.0F, (double)halfW, (double)(-backLength)).uv((double)1.0F, (double)1.0F).color(r, g, b, 0.0F).endVertex();
      buffer.vertex((double)0.0F, (double)halfW, (double)frontLength).uv((double)1.0F, (double)0.0F).color(r, g, b, alpha).endVertex();
      buffer.vertex((double)0.0F, (double)(-halfW), (double)frontLength).uv((double)0.0F, (double)0.0F).color(r, g, b, alpha).endVertex();
      tessellator.end();
   }

   @Nullable
   protected ResourceLocation getEntityTexture(EntityProjectileHebluLight entity) {
      return TEXTURE;
   }
}
