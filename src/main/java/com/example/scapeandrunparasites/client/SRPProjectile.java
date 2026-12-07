package com.example.scapeandrunparasites.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Matrix3f;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SRPProjectile<T extends Entity> extends EntityRenderer<T> {
   private final float scale;
   private ResourceLocation texture;

   public SRPProjectile(EntityRendererManager manager, float scale) {
      super(manager);
      this.scale = scale;
   }

   public SRPProjectile(EntityRendererManager manager, float scale, ResourceLocation sprite) {
      super(manager);
      this.scale = scale;
      this.setTexture(sprite);
   }

   public SRPProjectile<T> setTexture(ResourceLocation sprite) {
      this.texture = sprite;
      return this;
   }

   @Override
   public void render(T entityIn, float entityYaw, float partialTicks, MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn) {
      matrixStackIn.pushPose();
      matrixStackIn.scale(this.scale, this.scale, this.scale);
      matrixStackIn.mulPose(this.entityRenderDispatcher.cameraOrientation());
      matrixStackIn.mulPose(Vector3f.YP.rotationDegrees(180.0F));

      MatrixStack.Entry matrixEntry = matrixStackIn.last();
      Matrix4f poseMatrix = matrixEntry.pose();
      Matrix3f normalMatrix = matrixEntry.normal();

      IVertexBuilder ivertexbuilder = bufferIn.getBuffer(RenderType.entityCutoutNoCull(this.getTextureLocation(entityIn)));
      vertex(ivertexbuilder, poseMatrix, normalMatrix, packedLightIn, -0.5F, -0.25F, 0.0F, 1.0F);
      vertex(ivertexbuilder, poseMatrix, normalMatrix, packedLightIn, 0.5F, -0.25F, 1.0F, 1.0F);
      vertex(ivertexbuilder, poseMatrix, normalMatrix, packedLightIn, 0.5F, 0.75F, 1.0F, 0.0F);
      vertex(ivertexbuilder, poseMatrix, normalMatrix, packedLightIn, -0.5F, 0.75F, 0.0F, 0.0F);

      matrixStackIn.popPose();
      super.render(entityIn, entityYaw, partialTicks, matrixStackIn, bufferIn, packedLightIn);
   }

   private static void vertex(IVertexBuilder builder, Matrix4f pose, Matrix3f normal, int light, float x, float y, float u, float v) {
      builder.vertex(pose, x, y, 0.0F)
              .color(255, 255, 255, 255)
              .uv(u, v)
              .overlayCoords(OverlayTexture.NO_OVERLAY)
              .uv2(light)
              .normal(normal, 0.0F, 1.0F, 0.0F)
              .endVertex();
   }

   @Override
   public ResourceLocation getTextureLocation(T entity) {
      return this.texture;
   }
}
