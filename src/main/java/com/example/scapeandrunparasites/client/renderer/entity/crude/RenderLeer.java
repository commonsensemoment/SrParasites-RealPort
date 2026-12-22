package com.example.scapeandrunparasites.client.renderer.entity.crude;

import com.example.scapeandrunparasites.client.model.entity.crude.ModelLeer;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLeer;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;

public class RenderLeer extends RenderSRP<EntityLeer> {
   public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/leer.png");
   private static final ResourceLocation GUARDIAN_BEAM_TEXTURE = new ResourceLocation("srparasites:textures/entity/monster/test.png");
   public static final ResourceLocation TEXTURE_FROZEN = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/test.png");

   public RenderLeer(EntityRendererManager manager) {
      super(manager, new ModelLeer(), 0.8F);
   }

   protected void preRenderCallback(EntityLeer entitylivingbaseIn, float partialTickTime) {
      float f = entitylivingbaseIn.getSelfeFlashIntensity(partialTickTime);
      float f1 = 1.0F + MathHelper.sin(f * 100.0F) * f * 0.01F;
      f = MathHelper.clamp(f, 0.0F, 1.0F);
      f *= f;
      f *= f;
      float f2 = (1.0F + f * 0.4F) * f1;
      float f3 = (1.0F + f * 0.1F) / f1;
      RenderSystem.scalef(f2, f3, f2);
   }

   protected ResourceLocation getEntityTexture(EntityLeer entity) {
      switch (entity.getSkin()) {
         case 120:
            return TEXTURE_FROZEN;
         default:
            return TEXTURES;
      }
   }

   public void doRender(EntityLeer entity, double x, double y, double z, float entityYaw, float partialTicks) {
      super.render(entity, x, y, z, entityYaw, partialTicks);

      for(LivingEntity entitylivingbase : entity.getTargetedEntityVictims()) {
         if (entitylivingbase != null) {
            float f = 10.0F;
            Tessellator tessellator = Tessellator.last();
            BufferBuilder bufferbuilder = tessellator.getBuilder();
            this.entityTranslucent(GUARDIAN_BEAM_TEXTURE);
            RenderSystem.func_187421_b(3553, 10242, 10497);
            RenderSystem.func_187421_b(3553, 10243, 10497);
            RenderSystem.disableCull();
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            float f1 = 240.0F;
            OpenGlHelper.func_77475_a(33985, 240.0F, 240.0F);
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ONE, DestFactor.ZERO);
            float f2 = (float)entity.level.getGameTime() + partialTicks;
            float f3 = f2 * 0.5F % 1.0F;
            float f4 = entity.getStandingEyeHeight();
            RenderSystem.pushMatrix();
            RenderSystem.translatef((float)x, (float)y + f4, (float)z);
            Vector3d vec3d = this.getPosition(entitylivingbase, (double)entitylivingbase.height * (double)0.5F, partialTicks);
            Vector3d vec3d1 = this.getPosition(entity, (double)f4, partialTicks);
            Vector3d vec3d2 = vec3d.subtract(vec3d1);
            double d0 = vec3d2.length() + (double)1.0F;
            vec3d2 = vec3d2.normalize();
            float f5 = (float)Math.acos(vec3d2.y);
            float f6 = (float)Math.atan2(vec3d2.z, vec3d2.x);
            RenderSystem.rotatef((((float)Math.PI / 2F) + -f6) * (180F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
            RenderSystem.rotatef(f5 * (180F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
            int i = 1;
            double d1 = (double)f2 * 0.05 * (double)-1.5F;
            bufferbuilder.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            float f7 = f * f;
            int j = 64 + (int)(f7 * 191.0F);
            int k = 32 + (int)(f7 * 191.0F);
            int l = 128 - (int)(f7 * 64.0F);
            double d2 = 0.2;
            double d3 = 0.282;
            double d4 = (double)0.0F + Math.cos(d1 + 2.356194490192345) * 0.282;
            double d5 = (double)0.0F + Math.sin(d1 + 2.356194490192345) * 0.282;
            double d6 = (double)0.0F + Math.cos(d1 + (Math.PI / 4D)) * 0.282;
            double d7 = (double)0.0F + Math.sin(d1 + (Math.PI / 4D)) * 0.282;
            double d8 = (double)0.0F + Math.cos(d1 + 3.9269908169872414) * 0.282;
            double d9 = (double)0.0F + Math.sin(d1 + 3.9269908169872414) * 0.282;
            double d10 = (double)0.0F + Math.cos(d1 + 5.497787143782138) * 0.282;
            double d11 = (double)0.0F + Math.sin(d1 + 5.497787143782138) * 0.282;
            double d12 = (double)0.0F + Math.cos(d1 + Math.PI) * 0.2;
            double d13 = (double)0.0F + Math.sin(d1 + Math.PI) * 0.2;
            double d14 = (double)0.0F + Math.cos(d1 + (double)0.0F) * 0.2;
            double d15 = (double)0.0F + Math.sin(d1 + (double)0.0F) * 0.2;
            double d16 = (double)0.0F + Math.cos(d1 + (Math.PI / 2D)) * 0.2;
            double d17 = (double)0.0F + Math.sin(d1 + (Math.PI / 2D)) * 0.2;
            double d18 = (double)0.0F + Math.cos(d1 + (Math.PI * 1.5D)) * 0.2;
            double d19 = (double)0.0F + Math.sin(d1 + (Math.PI * 1.5D)) * 0.2;
            double d20 = (double)0.0F;
            double d21 = 0.4999;
            double d22 = (double)(-1.0F + f3);
            double d23 = d0 * (double)2.5F + d22;
            bufferbuilder.vertex(d12, d0, d13).uv(0.4999, d23).color(j, k, l, 255).endVertex();
            bufferbuilder.vertex(d12, (double)0.0F, d13).uv(0.4999, d22).color(j, k, l, 255).endVertex();
            bufferbuilder.vertex(d14, (double)0.0F, d15).uv((double)0.0F, d22).color(j, k, l, 255).endVertex();
            bufferbuilder.vertex(d14, d0, d15).uv((double)0.0F, d23).color(j, k, l, 255).endVertex();
            bufferbuilder.vertex(d16, d0, d17).uv(0.4999, d23).color(j, k, l, 255).endVertex();
            bufferbuilder.vertex(d16, (double)0.0F, d17).uv(0.4999, d22).color(j, k, l, 255).endVertex();
            bufferbuilder.vertex(d18, (double)0.0F, d19).uv((double)0.0F, d22).color(j, k, l, 255).endVertex();
            bufferbuilder.vertex(d18, d0, d19).uv((double)0.0F, d23).color(j, k, l, 255).endVertex();
            double d24 = (double)0.0F;
            if (entity.tickCount % 2 == 0) {
               d24 = (double)0.5F;
            }

            bufferbuilder.vertex(d4, d0, d5).uv((double)0.5F, d24 + (double)0.5F).color(j, k, l, 255).endVertex();
            bufferbuilder.vertex(d6, d0, d7).uv((double)1.0F, d24 + (double)0.5F).color(j, k, l, 255).endVertex();
            bufferbuilder.vertex(d10, d0, d11).uv((double)1.0F, d24).color(j, k, l, 255).endVertex();
            bufferbuilder.vertex(d8, d0, d9).uv((double)0.5F, d24).color(j, k, l, 255).endVertex();
            tessellator.end();
            RenderSystem.popMatrix();
         }
      }

   }

   private Vector3d getPosition(LivingEntity entityLivingBaseIn, double p_177110_2_, float p_177110_4_) {
      double d0 = entityLivingBaseIn.xOld + (entityLivingBaseIn.getX() - entityLivingBaseIn.xOld) * (double)p_177110_4_;
      double d1 = p_177110_2_ + entityLivingBaseIn.yOld + (entityLivingBaseIn.getY() - entityLivingBaseIn.yOld) * (double)p_177110_4_;
      double d2 = entityLivingBaseIn.zOld + (entityLivingBaseIn.getZ() - entityLivingBaseIn.zOld) * (double)p_177110_4_;
      return new Vector3d(d0, d1, d2);
   }
}
