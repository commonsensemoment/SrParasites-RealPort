package com.example.scapeandrunparasites.client.renderer.entity;

import com.example.scapeandrunparasites.client.model.entity.ModelProjectileHomming;
import com.example.scapeandrunparasites.entity.projectile.EntityProjectileHomming;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RenderProjectileHomming extends EntityRenderer<EntityProjectileHomming> {
   private static final ResourceLocation EVOKER_ILLAGER_FANGS = new ResourceLocation("srparasites:textures/entity/projectile/projectileh.png");
   private final ModelProjectileHomming model = new ModelProjectileHomming();

   public RenderProjectileHomming(EntityRendererManager renderManagerIn) {
      super(renderManagerIn);
   }

   @Override
   public void render(EntityProjectileHomming entity, float entityYaw, float partialTicks, MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn) {
      matrixStackIn.pushPose();
      float f = this.rotLerp(entity.yRotO, entity.yRot, partialTicks);
      float f1 = MathHelper.lerp(partialTicks, entity.xRotO, entity.xRot);
      float f2 = (float) entity.tickCount + partialTicks;
      matrixStackIn.translate(0.0D, 0.15000000596046448D, 0.0D);
      matrixStackIn.mulPose(Vector3f.YP.rotationDegrees(MathHelper.sin(f2 * 0.1F) * 180.0F));
      matrixStackIn.mulPose(Vector3f.XP.rotationDegrees(MathHelper.cos(f2 * 0.1F) * 180.0F));
      matrixStackIn.mulPose(Vector3f.ZP.rotationDegrees(MathHelper.sin(f2 * 0.15F) * 360.0F));
      matrixStackIn.scale(-0.5F, -0.5F, 0.5F);
      this.model.setupAnim(entity, 0.0F, 0.0F, 0.0F, f, f1);
      IVertexBuilder ivertexbuilder = bufferIn.getBuffer(this.model.renderType(EVOKER_ILLAGER_FANGS));
      this.model.renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
      matrixStackIn.scale(1.5F, 1.5F, 1.5F);
      IVertexBuilder ivertexbuilder1 = bufferIn.getBuffer(RenderType.entityTranslucent(EVOKER_ILLAGER_FANGS));
      this.model.renderToBuffer(matrixStackIn, ivertexbuilder1, packedLightIn, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 0.5F);
      matrixStackIn.popPose();
      super.render(entity, entityYaw, partialTicks, matrixStackIn, bufferIn, packedLightIn);
   }

   @Override
   public ResourceLocation getTextureLocation(EntityProjectileHomming entity) {
      return EVOKER_ILLAGER_FANGS;
   }

   private float rotLerp(float prevRotation, float rotation, float partialTicks) {
      float f;
      for (f = rotation - prevRotation; f < -180.0F; f += 360.0F) {
      }

      while (f >= 180.0F) {
         f -= 360.0F;
      }

      return prevRotation + partialTicks * f;
   }
}
