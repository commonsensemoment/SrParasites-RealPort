package com.example.scapeandrunparasites.client.renderer;

import com.example.scapeandrunparasites.client.model.ModelSRP;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPCosmical;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.LivingRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;

@OnlyIn(Dist.CLIENT)
public abstract class RenderCosmical<T extends EntityPCosmical, M extends EntityModel<T>> extends RenderMalleable<T, M> {
   protected ModelSRP<T> mainModel2;
   private static final ResourceLocation GUARDIAN_BEAM_TEXTURE = new ResourceLocation("srparasites:textures/entity/layer/cosmichasking.png");

   public RenderCosmical(EntityRendererManager rendermanagerIn, ModelBase modelbaseIn, float shadowsizeIn) {
      super(rendermanagerIn, modelbaseIn, shadowsizeIn);
      this.mainModel2 = (ModelSRP)modelbaseIn;
      this.addLayer(new LayerCosmicalHacking(this, this.mainModel2));
   }

   public void doRender(T entity, double x, double y, double z, float entityYaw, float partialTicks) {
      super.render(entity, x, y, z, entityYaw, partialTicks);
      this.doRenderCosmical(entity, x, y, z, entityYaw, partialTicks);
      this.doRenderLaser(entity, x, y, z, entityYaw, partialTicks);
   }

   public void doRenderLaser(T entity, double x, double y, double z, float entityYaw, float partialTicks) {
      for(LivingEntity entitylivingbase : ((EntityPCosmical)entity).getTargetedEntityVictims()) {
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
            int j = 178 + (int)(f7 * 191.0F);
            int k = 0 + (int)(f7 * 191.0F);
            int l = 250 - (int)(f7 * 64.0F);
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

   public void doRenderCosmical(T entity, double x, double y, double z, float entityYaw, float partialTicks) {
      if (!entity.getCloneC()) {
         if (!MinecraftForge.EVENT_BUS.post(new RenderLivingEvent.Pre(entity, this, partialTicks, x, y, z))) {
            RenderSystem.pushMatrix();
            RenderSystem.disableCull();
            this.mainModel2.attackTime = this.getAttackAnim(entity, partialTicks);
            boolean shouldSit = entity.isPassenger() && entity.getVehicle() != null && entity.getVehicle().shouldRiderSit();
            this.mainModel2.riding = shouldSit;
            this.mainModel2.young = entity.isBaby();

            try {
               float f = this.rotLerp(entity.yBodyRotO, entity.yBodyRot, partialTicks);
               float f1 = this.rotLerp(entity.yHeadRotO, entity.yHeadRot, partialTicks);
               float f2 = f1 - f;
               if (shouldSit && entity.getVehicle() instanceof LivingEntity) {
                  LivingEntity entitylivingbase = (LivingEntity)entity.getVehicle();
                  f = this.rotLerp(entitylivingbase.yBodyRotO, entitylivingbase.yBodyRot, partialTicks);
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

               float f7 = entity.xRotO + (entity.xRot - entity.xRotO) * partialTicks;
               this.getStepZ(entity, x, y, z);
               float f8 = this.getBob(entity, partialTicks);
               this.setupRotations(entity, f8, f, partialTicks);
               float f4 = this.prepareScaleCosmical(entity, partialTicks);
               float f5 = 0.0F;
               float f6 = 0.0F;
               if (!entity.isPassenger()) {
                  f5 = entity.animationSpeedOld + (entity.animationSpeed - entity.animationSpeedOld) * partialTicks;
                  f6 = entity.animationPosition - entity.animationSpeed * (1.0F - partialTicks);
                  if (entity.isBaby()) {
                     f6 *= 3.0F;
                  }

                  if (f5 > 1.0F) {
                     f5 = 1.0F;
                  }

                  f2 = f1 - f;
               }

               RenderSystem.enableAlphaTest();
               this.mainModel2.prepareMobModel(entity, f6, f5, partialTicks);
               this.mainModel2.setRotationAnglesCosmical(f6, f5, f8, f2, f7, f4, entity);
               if (this.field_188301_f) {
                  boolean flag1 = this.func_177088_c(entity);
                  RenderSystem.pushPose();
                  RenderSystem.translate(this.mulPose(entity));
                  if (!this.field_188323_j) {
                     this.renderModelCosmical(entity, f6, f5, f8, f2, f7, f4);
                  }

                  this.func_177093_a(entity, f6, f5, partialTicks, f8, f2, f7, f4);
                  RenderSystem.func_187417_n();
                  RenderSystem.func_179119_h();
                  if (flag1) {
                     this.func_180565_e();
                  }
               } else {
                  this.renderModelCosmical(entity, f6, f5, f8, f2, f7, f4);
                  RenderSystem.depthMask(true);
                  this.func_177093_a(entity, f6, f5, partialTicks, f8, f2, f7, f4);
               }

               RenderSystem.itemEntityTranslucentCull();
            } catch (Exception var20) {
            }

            RenderSystem.activeTexture(33985);
            RenderSystem.enableTexture();
            RenderSystem.activeTexture(33984);
            RenderSystem.enableCull();
            RenderSystem.popMatrix();
            MinecraftForge.EVENT_BUS.post(new RenderLivingEvent.Post(entity, this, partialTicks, x, y, z));
         }
      }
   }

   protected void renderModel(T entitylivingbaseIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
      if (entitylivingbaseIn.getCloneC()) {
         boolean flag = this.func_193115_c(entitylivingbaseIn);
         boolean flag1 = !flag && !entitylivingbaseIn.isInvisibleTo(Minecraft.getInstance().player);
         if (flag || flag1) {
            if (!this.bindEntityTextureCosmical(entitylivingbaseIn)) {
               return;
            }

            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 0.5F);
            RenderSystem.depthMask(true);
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
            RenderSystem.alphaFunc(516, 0.003921569F);
            if (entitylivingbaseIn.getShadowStatus()) {
               this.mainModel2.setupAnim(entitylivingbaseIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor);
            }

            RenderSystem.disableBlend();
            RenderSystem.alphaFunc(516, 0.1F);
            RenderSystem.depthMask(true);
         }

      } else {
         boolean flag = this.func_193115_c(entitylivingbaseIn);
         boolean flag1 = !flag && !entitylivingbaseIn.isInvisibleTo(Minecraft.getInstance().player);
         if (flag || flag1) {
            if (!this.func_180548_c(entitylivingbaseIn)) {
               return;
            }

            if (flag1) {
               RenderSystem.func_187408_a(Profile.TRANSPARENT_MODEL);
            }

            this.field_77045_g.setupAnim(entitylivingbaseIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor);
            if (flag1) {
               RenderSystem.func_187440_b(Profile.TRANSPARENT_MODEL);
            }
         }

      }
   }

   protected void renderModelCosmical(T entitylivingbaseIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
      boolean flag = this.func_193115_c(entitylivingbaseIn);
      boolean flag1 = !flag && !entitylivingbaseIn.isInvisibleTo(Minecraft.getInstance().player);
      if (flag || flag1) {
         if (!this.bindEntityTextureCosmical(entitylivingbaseIn)) {
            return;
         }

         RenderSystem.color4f(1.0F, 1.0F, 1.0F, entitylivingbaseIn.shadowDamageR);
         RenderSystem.depthMask(true);
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
         RenderSystem.alphaFunc(516, 0.003921569F);
         if (entitylivingbaseIn.getShadowStatus()) {
            this.mainModel2.renderC(entitylivingbaseIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor);
         }

         RenderSystem.disableBlend();
         RenderSystem.alphaFunc(516, 0.1F);
         RenderSystem.depthMask(true);
      }

   }

   protected abstract ResourceLocation getEntityTextureCosmical(T entity);

   protected void preRenderCallback(T entitylivingbaseIn, float partialTickTime) {
      if (entitylivingbaseIn.getCloneC()) {
         RenderSystem.scale(1.2, 1.2, 1.2);
      }

   }

   protected float prepareScaleCosmical(T entitylivingbaseIn, float partialTicks) {
      RenderSystem.func_179091_B();
      RenderSystem.scalef(-1.0F, -1.0F, 1.0F);
      this.preRenderCallbackCosmical(entitylivingbaseIn, partialTicks);
      float f = 0.0625F;
      RenderSystem.translatef(0.0F, -1.85F, 0.0F);
      return 0.0625F;
   }

   protected void preRenderCallbackCosmical(T entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
      matrixStackIn.scale(1.2F, 1.2F, 1.2F);
   }
}
