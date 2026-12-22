package com.example.scapeandrunparasites.client.renderer.entity.misc;

import com.example.scapeandrunparasites.client.model.ModelSRP;
import com.example.scapeandrunparasites.client.model.entity.misc.ModelMeteor;
import com.example.scapeandrunparasites.client.model.entity.misc.ModelOrbScary;
import com.example.scapeandrunparasites.entity.EntityOrbScary;
import com.example.scapeandrunparasites.entity.projectile.EntityMeteor;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.text.TextFormatting;

public class RenderScaryOrb extends Render<EntityMeteor> {
   protected ModelSRP mainModel2 = new ModelMeteor();
   public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/projectile/meteor.png");

   public RenderMeteor(EntityRendererManager p_i47208_1_) {
      super(p_i47208_1_);
   }

   public boolean shouldRender(EntityMeteor livingEntity, ICamera camera, double camX, double camY, double camZ) {
      return true;
   }

   protected ResourceLocation getEntityTexture(EntityMeteor entity) {
      return TEXTURES;
   }

   public void doRender(EntityMeteor entity, double x, double y, double z, float entityYaw, float partialTicks) {
      super.render(entity, x, y, z, entityYaw, partialTicks);
      this.doRenderCosmical(entity, x, y, z, entityYaw, partialTicks);
   }

   public void doRenderCosmical(EntityMeteor entity, double x, double y, double z, float entityYaw, float partialTicks) {
      RenderSystem.pushMatrix();
      RenderSystem.disableCull();
      boolean shouldSit = entity.isPassenger() && entity.getVehicle() != null && entity.getVehicle().shouldRiderSit();
      this.mainModel2.riding = shouldSit;

      try {
         float f = this.interpolateRotation(entity.prevRenderYawOffset, entity.renderYawOffset, partialTicks);
         float f1 = this.interpolateRotation(entity.prevRotationYawHead, entity.rotationYawHead, partialTicks);
         float f2 = f1 - f;
         if (shouldSit && entity.getVehicle() instanceof LivingEntity) {
            LivingEntity entitylivingbase = (LivingEntity)entity.getVehicle();
            f = this.interpolateRotation(entitylivingbase.yBodyRotO, entitylivingbase.yBodyRot, partialTicks);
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
         this.renderLivingAt(entity, x, y, z);
         float f8 = this.handleRotationFloat(entity, partialTicks);
         this.applyRotations(entity, f8, f, partialTicks);
         float f4 = this.prepareScaleCosmical(entity, partialTicks);
         float f5 = 0.0F;
         float f6 = 0.0F;
         if (!entity.isPassenger()) {
            f5 = entity.prevLimbSwingAmount + (entity.limbSwingAmount - entity.prevLimbSwingAmount) * partialTicks;
            f6 = entity.limbSwing - entity.limbSwingAmount * (1.0F - partialTicks);
            if (f5 > 1.0F) {
               f5 = 1.0F;
            }

            f2 = f1 - f;
         }

         RenderSystem.enableAlphaTest();
         this.mainModel2.setLivingAnimations(entity, f6, f5, partialTicks);
         this.mainModel2.setupAnim(f6, f5, f8, f2, f7, f4, entity);
         this.mainModel2.setRotationAnglesCosmical(f6, f5, f8, f2, f7, f4, entity);
         if (this.field_188301_f) {
            RenderSystem.pushPose();
            RenderSystem.translate(this.mulPose(entity));
            RenderSystem.func_187417_n();
            RenderSystem.func_179119_h();
         } else {
            this.renderModelCosmical(entity, f6, f5, f8, f2, f7, f4);
            RenderSystem.depthMask(true);
         }

         RenderSystem.itemEntityTranslucentCull();
      } catch (Exception var19) {
      }

      RenderSystem.activeTexture(33985);
      RenderSystem.enableTexture();
      RenderSystem.activeTexture(33984);
      RenderSystem.enableCull();
      RenderSystem.popMatrix();
   }

   protected void renderModelCosmical(EntityMeteor entitylivingbaseIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
      boolean flag = false;
      boolean flag1 = !flag && !entitylivingbaseIn.isInvisibleTo(Minecraft.getInstance().player);
      if (flag || flag1) {
         if (!this.bindEntityTextureCosmical(entitylivingbaseIn)) {
            return;
         }

         this.mainModel2.setupAnim(entitylivingbaseIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor);
      }

   }

   protected boolean bindEntityTextureCosmical(EntityMeteor entity) {
      ResourceLocation resourcelocation = this.getEntityTexture(entity);
      if (resourcelocation == null) {
         return false;
      } else {
         this.entityTranslucent(resourcelocation);
         return true;
      }
   }

   protected float prepareScaleCosmical(EntityMeteor entitylivingbaseIn, float partialTicks) {
      RenderSystem.func_179091_B();
      RenderSystem.scalef(-1.0F, -1.0F, 1.0F);
      this.preRenderCallbackCosmical(entitylivingbaseIn, partialTicks);
      float f = 0.0625F;
      RenderSystem.translatef(0.0F, -1.501F, 0.0F);
      return 0.0625F;
   }

   protected void preRenderCallbackCosmical(EntityMeteor entitylivingbaseIn, float partialTickTime) {
      float f = 1.0F;
      float f1 = 1.0F + MathHelper.sin(f * 100.0F) * f * 0.01F;
      f = MathHelper.clamp(f, 0.0F, 1.1F);
      f *= f;
      f *= f;
      float f2 = (1.0F + f * 0.4F) * f1;
      float f3 = (1.0F + f * 0.1F) / f1;
      float plusX = 0.5F;
      float plusY = 0.5F;
      if (!entitylivingbaseIn.getRoot()) {
         plusX = -0.8F;
         plusY = -0.8F;
      }

      RenderSystem.scalef(plusX + f2, plusY + f3, plusX + f2);
   }

   protected void renderLivingAt(EntityMeteor entityLivingBaseIn, double x, double y, double z) {
      RenderSystem.translatef((float)x, (float)y, (float)z);
   }

   protected float handleRotationFloat(EntityMeteor livingBase, float partialTicks) {
      return (float)livingBase.tickCount + partialTicks;
   }

   protected void applyRotations(EntityMeteor entityLiving, float ageInTicks, float rotationYaw, float partialTicks) {
      RenderSystem.rotatef(180.0F - rotationYaw, 0.0F, 1.0F, 0.0F);
      if (entityLiving.deathTime > 0) {
         float f = ((float)entityLiving.deathTime + partialTicks - 1.0F) / 20.0F * 1.6F;
         f = MathHelper.sqrt(f);
         if (f > 1.0F) {
            f = 1.0F;
         }

         RenderSystem.rotatef(f * 90.0F, 0.0F, 0.0F, 1.0F);
      } else {
         String s = TextFormatting.stripFormatting(entityLiving.getString());
         if (s != null && ("Dinnerbone".equals(s) || "Grumm".equals(s))) {
            RenderSystem.translatef(0.0F, entityLiving.height + 0.1F, 0.0F);
            RenderSystem.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
         }
      }

   }

    public RenderScaryOrb(EntityRendererManager manager) {
        super(manager);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityOrbScary entity) {
        return TEXTURES;
    }

    @Override
    public void render(EntityOrbScary entity, float entityYaw, float partialTicks, MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn) {
        super.render(entity, entityYaw, partialTicks, matrixStackIn, bufferIn, packedLightIn);
        this.renderCosmical(entity, entityYaw, partialTicks, matrixStackIn, bufferIn, packedLightIn);
    }

    public void renderCosmical(EntityOrbScary entity, float entityYaw, float partialTicks, MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn) {
        matrixStackIn.pushPose();
        boolean shouldSit = entity.isPassenger() && entity.getVehicle() != null && entity.getVehicle().shouldRiderSit();
        this.mainModel2.riding = shouldSit;
        float f = MathHelper.rotLerp(partialTicks, entity.yRotO, entity.yRot);
        float f1 = f;
        float f2 = 0.0F;
        if (shouldSit && entity.getVehicle() instanceof LivingEntity) {
            LivingEntity entitylivingbase = (LivingEntity)entity.getVehicle();
            f = MathHelper.rotLerp(partialTicks, entitylivingbase.yBodyRotO, entitylivingbase.yBodyRot);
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

        float f7 = MathHelper.lerp(partialTicks, entity.xRotO, entity.xRot);
        float f8 = this.handleRotationFloat(entity, partialTicks);
        this.applyRotations(entity, matrixStackIn, f8, f, partialTicks);
        this.prepareScale(entity, matrixStackIn, partialTicks);
        float f5 = 0.0F;
        float f6 = 0.0F;

        this.mainModel2.prepareMobModel(entity, f6, f5, partialTicks);
        this.mainModel2.setupAnim(entity, f6, f5, f8, f2, f7);
        this.mainModel2.setRotationAnglesCosmical(f6, f5, f8, f2, f7, 0.0625F, entity);
        ResourceLocation texture = this.getTextureLocation(entity);
        RenderType renderType = RenderType.entityTranslucent(texture);
        int overlay = OverlayTexture.NO_OVERLAY;
        float modelAlpha = 0.35F;
        IVertexBuilder ivertexbuilder = bufferIn.getBuffer(renderType);
        this.mainModel2.renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, overlay, 1.0F, 1.0F, 1.0F, modelAlpha);
        matrixStackIn.popPose();
    }

    protected void prepareScale(EntityOrbScary entitylivingbaseIn, MatrixStack matrixStackIn, float partialTicks) {
        matrixStackIn.scale(-1.0F, -1.0F, 1.0F);
        this.scale(entitylivingbaseIn, matrixStackIn, partialTicks);
        matrixStackIn.translate(0.0D, -1.501D, 0.0D);
    }

    protected void scale(EntityOrbScary entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
        float f = entitylivingbaseIn.getSelfeFlashIntensity(partialTickTime);
        float f1 = 1.0F + MathHelper.sin(f * 100.0F) * f * 0.1F;
        f = MathHelper.clamp(f, 0.0F, 1.0F);
        f *= f;
        f *= f;
        float f2 = (1.0F + f * 0.4F) * f1;
        float f3 = (1.0F + f * 0.1F) / f1;
        float plusX = entitylivingbaseIn.getBbWidth() * 2.0F;
        float plusY = entitylivingbaseIn.getBbHeight() * 1.9F;
        matrixStackIn.scale(plusX + f2, plusY + f3, plusX + f2);
    }

    protected void applyRotations(EntityOrbScary entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        matrixStackIn.mulPose(Vector3f.YP.rotationDegrees(180.0F - rotationYaw));
        if (entityLiving.deathTime > 0) {
            float f = ((float)entityLiving.deathTime + partialTicks - 1.0F) / 20.0F * 1.6F;
            f = MathHelper.sqrt(f);
            if (f > 1.0F) {
                f = 1.0F;
            }

            matrixStackIn.mulPose(Vector3f.ZP.rotationDegrees(f * 90.0F));
        } else if (entityLiving.hasCustomName()) {
            String s = TextFormatting.stripFormatting(entityLiving.getName().getString());
            if (s != null && ("Dinnerbone".equals(s) || "Grumm".equals(s))) {
                matrixStackIn.translate(0.0D, (double)(entityLiving.getBbHeight() + 0.1F), 0.0D);
                matrixStackIn.mulPose(Vector3f.ZP.rotationDegrees(180.0F));
            }
        }
    }
}
