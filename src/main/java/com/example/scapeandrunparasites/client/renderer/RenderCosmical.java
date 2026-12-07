package com.example.scapeandrunparasites.client.renderer;

import com.example.scapeandrunparasites.client.model.ModelSRP;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPCosmical;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.LivingRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;

@OnlyIn(Dist.CLIENT)
public abstract class RenderCosmical<T extends EntityPCosmical, M extends EntityModel<T>> extends RenderMalleable<T, M> {
   protected ModelSRP<T> mainModel2;

   @SuppressWarnings("unchecked")
   public RenderCosmical(EntityRendererManager rendermanagerIn, M modelbaseIn, float shadowsizeIn) {
      super(rendermanagerIn, modelbaseIn, shadowsizeIn);
      this.mainModel2 = (ModelSRP<T>) modelbaseIn;
   }

   public RenderCosmical(EntityRendererManager rendermanagerIn, M modelbaseIn, ModelSRP<T> modelbaseIn2, float shadowsizeIn) {
      super(rendermanagerIn, modelbaseIn, shadowsizeIn);
      this.mainModel2 = modelbaseIn2;
   }

   @Override
   public void render(T entity, float entityYaw, float partialTicks, MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn) {
      super.render(entity, entityYaw, partialTicks, matrixStackIn, bufferIn, packedLightIn);
      this.doRenderCosmical(entity, entityYaw, partialTicks, matrixStackIn, bufferIn, packedLightIn);
   }

   public void doRenderCosmical(T entity, float entityYaw, float partialTicks, MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn) {
      if (!MinecraftForge.EVENT_BUS.post(new RenderLivingEvent.Pre<T, M>(entity, this, partialTicks, matrixStackIn, bufferIn, packedLightIn))) {
         matrixStackIn.pushPose();
         this.mainModel2.attackTime = this.getAttackAnim(entity, partialTicks);
         boolean shouldSit = entity.isPassenger() && entity.getVehicle() != null && entity.getVehicle().shouldRiderSit();
         this.mainModel2.riding = shouldSit;
         this.mainModel2.young = entity.isBaby();

         float f = MathHelper.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
         float f1 = MathHelper.rotLerp(partialTicks, entity.yHeadRotO, entity.yHeadRot);
         float f2 = f1 - f;
         if (shouldSit && entity.getVehicle() instanceof LivingEntity) {
            LivingEntity livingentity = (LivingEntity) entity.getVehicle();
            f = MathHelper.rotLerp(partialTicks, livingentity.yBodyRotO, livingentity.yBodyRot);
            f2 = f1 - f;
            float f3 = MathHelper.wrapDegrees(f2);
            if (f3 < -85.0F) {
               f3 = -85.0F;
            }

            if (f3 >= 85.0F) {
               f3 = 85.0F;
            }

            f = f1 - f3;
            if (f3 * f3 > 2500.0F) {
               f += f3 * 0.2F;
            }

            f2 = f1 - f;
         }

         float f6 = MathHelper.lerp(partialTicks, entity.xRotO, entity.xRot);
         if (entity.getPose() == Pose.SLEEPING) {
            Direction direction = entity.getBedOrientation();
            if (direction != null) {
               float f4 = entity.getEyeHeight(Pose.STANDING) - 0.1F;
               matrixStackIn.translate((double) ((float) (-direction.getStepX()) * f4), 0.0D, (double) ((float) (-direction.getStepZ()) * f4));
            }
         }

         float f7 = this.getBob(entity, partialTicks);
         this.setupRotations(entity, matrixStackIn, f7, f, partialTicks);
         matrixStackIn.scale(-1.0F, -1.0F, 1.0F);
         this.preRenderCallbackCosmical(entity, matrixStackIn, partialTicks);
         matrixStackIn.translate(0.0D, -1.5010000467300415D, 0.0D);
         float f8 = 0.0F;
         float f5 = 0.0F;
         if (!shouldSit && entity.isAlive()) {
            f8 = MathHelper.lerp(partialTicks, entity.animationSpeedOld, entity.animationSpeed);
            f5 = entity.animationPosition - entity.animationSpeed * (1.0F - partialTicks);
            if (entity.isBaby()) {
               f5 *= 3.0F;
            }

            if (f8 > 1.0F) {
               f8 = 1.0F;
            }
         }

         this.mainModel2.prepareMobModel(entity, f5, f8, partialTicks);
         this.mainModel2.setRotationAnglesCosmical(f5, f8, f7, f2, f6, 0.0625F, entity);

         Minecraft minecraft = Minecraft.getInstance();
         boolean flag = this.isBodyVisible(entity);
         boolean flag1 = !flag && !entity.isInvisibleTo(minecraft.player);
         if (flag || flag1) {
            ResourceLocation resourcelocation = this.getEntityTextureCosmical(entity);
            if (resourcelocation != null) {
               IVertexBuilder ivertexbuilder = bufferIn.getBuffer(RenderType.entityTranslucent(resourcelocation));
               int overlay = LivingRenderer.getOverlayCoords(entity, this.getWhiteOverlayProgress(entity, partialTicks));
               this.mainModel2.renderCosmical(matrixStackIn, ivertexbuilder, packedLightIn, overlay, 1.0F, 1.0F, 1.0F, 0.35F);
            }
         }

         if (!entity.isSpectator()) {
            for (LayerRenderer<T, M> layerrenderer : this.layers) {
               layerrenderer.render(matrixStackIn, bufferIn, packedLightIn, entity, f5, f8, partialTicks, f7, f2, f6);
            }
         }

         matrixStackIn.popPose();
         MinecraftForge.EVENT_BUS.post(new RenderLivingEvent.Post<T, M>(entity, this, partialTicks, matrixStackIn, bufferIn, packedLightIn));
      }
   }

   protected abstract ResourceLocation getEntityTextureCosmical(T entity);

   protected void preRenderCallbackCosmical(T entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
      matrixStackIn.scale(1.2F, 1.2F, 1.2F);
   }
}
