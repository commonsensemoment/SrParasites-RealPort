package com.example.scapeandrunparasites.client.renderer.entity.adapted;

import com.example.scapeandrunparasites.client.model.entity.adapted.ModelRanracAdapted;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityRanracAdapted;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.ClippingHelper;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Matrix3f;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.math.vector.Vector3f;

public class RenderRanracAdapted extends RenderMalleable<EntityRanracAdapted, ModelRanracAdapted> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/ranraca.png");
    public static final ResourceLocation TEXTUREV = new ResourceLocation("srparasites:textures/entity/monster/ranracav.png");
    public static final ResourceLocation TEXTUREB = new ResourceLocation("srparasites:textures/entity/monster/ranracab.png");
    public static final ResourceLocation TEXTUREH = new ResourceLocation("srparasites:textures/entity/monster/ranracah.png");
   public static final ResourceLocation TEXTURE_FROZEN = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/test.png");
    private static final ResourceLocation GUARDIAN_BEAM_TEXTURE = new ResourceLocation("textures/entity/guardian_beam.png");

    public RenderRanracAdapted(EntityRendererManager manager) {
        super(manager, new ModelRanracAdapted(), 1.0F);
    }

   protected ResourceLocation getEntityTexture(EntityRanracAdapted entity) {
      switch (entity.getSkin()) {
         case 5:
            return TEXTUREV;
         case 6:
            return TEXTUREB;
         case 7:
            return TEXTUREH;
         case 120:
            return TEXTURE_FROZEN;
         default:
            return TEXTURES;
      }
   }

    @Override
    protected void scale(EntityRanracAdapted entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
        float f = entitylivingbaseIn.getSelfeFlashIntensity(partialTickTime);
        float f1 = 1.0F + MathHelper.sin(f * 100.0F) * f * 0.01F;
        f = MathHelper.clamp(f, 0.0F, 1.5F);
        f *= f;
        f *= f;
        float f2 = (1.0F + f * 0.4F) * f1;
        float f3 = (1.0F + f * 0.1F) / f1;
        matrixStackIn.scale(f2, f3, f2);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityRanracAdapted entity) {
        switch (entity.getSkin()) {
            case 5:
                return TEXTUREV;
            case 6:
                return TEXTUREB;
            case 7:
                return TEXTUREH;
            case 120:
                return STEXTURE;
            default:
                return TEXTURES;
        }
    }

    private static final RenderType BEAM_RENDER_TYPE = RenderType.entityCutoutNoCull(GUARDIAN_BEAM_TEXTURE);

    @Override
    public boolean shouldRender(EntityRanracAdapted livingEntity, ClippingHelper camera, double camX, double camY, double camZ) {
        return super.shouldRender(livingEntity, camera, camX, camY, camZ);
    }

    @Override
    public void render(EntityRanracAdapted entity, float entityYaw, float partialTicks, MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn) {
        super.render(entity, entityYaw, partialTicks, matrixStackIn, bufferIn, packedLightIn);
        LivingEntity entitylivingbase = entity.getTargetedEntity();
        if (entitylivingbase != null) {
            float f = 10.0F;
            float f2 = (float)entity.level.getGameTime() + partialTicks;
            float f3 = f2 * 0.5F % 1.0F;
            float f4 = entity.getEyeHeight();
            matrixStackIn.pushPose();
            matrixStackIn.translate(0.0D, (double)f4, 0.0D);
            Vector3d vec3d = this.getPosition(entitylivingbase, (double)entitylivingbase.getBbHeight() * (double)0.5F, partialTicks);
            Vector3d vec3d1 = this.getPosition(entity, (double)f4, partialTicks);
            Vector3d vec3d2 = vec3d.subtract(vec3d1);
            double d0 = vec3d2.length() + (double)1.0F;
            vec3d2 = vec3d2.normalize();
            float f5 = (float)Math.acos(vec3d2.y);
            float f6 = (float)Math.atan2(vec3d2.z, vec3d2.x);
            matrixStackIn.mulPose(Vector3f.YP.rotationDegrees((((float)Math.PI / 2F) + -f6) * (180F / (float)Math.PI)));
            matrixStackIn.mulPose(Vector3f.XP.rotationDegrees(f5 * (180F / (float)Math.PI)));
            int i = 1;
            double d1 = (double)f2 * 0.05 * (double)-1.5F;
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
            IVertexBuilder ivertexbuilder = bufferIn.getBuffer(BEAM_RENDER_TYPE);
            MatrixStack.Entry matrixstack$entry = matrixStackIn.last();
            Matrix4f matrix4f = matrixstack$entry.pose();
            Matrix3f matrix3f = matrixstack$entry.normal();
            vertex(ivertexbuilder, matrix4f, matrix3f, (float)(d12), (float)(d0), (float)(d13), j, k, l, (float)(0.4999), (float)(d23));
            vertex(ivertexbuilder, matrix4f, matrix3f, (float)(d12), (float)((double)0.0F), (float)(d13), j, k, l, (float)(0.4999), (float)(d22));
            vertex(ivertexbuilder, matrix4f, matrix3f, (float)(d14), (float)((double)0.0F), (float)(d15), j, k, l, (float)((double)0.0F), (float)(d22));
            vertex(ivertexbuilder, matrix4f, matrix3f, (float)(d14), (float)(d0), (float)(d15), j, k, l, (float)((double)0.0F), (float)(d23));
            vertex(ivertexbuilder, matrix4f, matrix3f, (float)(d16), (float)(d0), (float)(d17), j, k, l, (float)(0.4999), (float)(d23));
            vertex(ivertexbuilder, matrix4f, matrix3f, (float)(d16), (float)((double)0.0F), (float)(d17), j, k, l, (float)(0.4999), (float)(d22));
            vertex(ivertexbuilder, matrix4f, matrix3f, (float)(d18), (float)((double)0.0F), (float)(d19), j, k, l, (float)((double)0.0F), (float)(d22));
            vertex(ivertexbuilder, matrix4f, matrix3f, (float)(d18), (float)(d0), (float)(d19), j, k, l, (float)((double)0.0F), (float)(d23));
            double d24 = (double)0.0F;
            if (entity.tickCount % 2 == 0) {
                d24 = (double)0.5F;
            }

            vertex(ivertexbuilder, matrix4f, matrix3f, (float)(d4), (float)(d0), (float)(d5), j, k, l, (float)((double)0.5F), (float)(d24 + (double)0.5F));
            vertex(ivertexbuilder, matrix4f, matrix3f, (float)(d6), (float)(d0), (float)(d7), j, k, l, (float)((double)1.0F), (float)(d24 + (double)0.5F));
            vertex(ivertexbuilder, matrix4f, matrix3f, (float)(d10), (float)(d0), (float)(d11), j, k, l, (float)((double)1.0F), (float)(d24));
            vertex(ivertexbuilder, matrix4f, matrix3f, (float)(d8), (float)(d0), (float)(d9), j, k, l, (float)((double)0.5F), (float)(d24));
            matrixStackIn.popPose();
        }
    }

    private static void vertex(IVertexBuilder consumer, Matrix4f matrix4f, Matrix3f matrix3f, float x, float y, float z, int red, int green, int blue, float u, float v) {
        consumer.vertex(matrix4f, x, y, z).color(red, green, blue, 255).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(matrix3f, 0.0F, 1.0F, 0.0F).endVertex();
    }

    private Vector3d getPosition(LivingEntity entityLivingBaseIn, double p_177110_2_, float p_177110_4_) {
        double d0 = entityLivingBaseIn.xOld + (entityLivingBaseIn.getX() - entityLivingBaseIn.xOld) * (double)p_177110_4_;
        double d1 = p_177110_2_ + entityLivingBaseIn.yOld + (entityLivingBaseIn.getY() - entityLivingBaseIn.yOld) * (double)p_177110_4_;
        double d2 = entityLivingBaseIn.zOld + (entityLivingBaseIn.getZ() - entityLivingBaseIn.zOld) * (double)p_177110_4_;
        return new Vector3d(d0, d1, d2);
    }
}
