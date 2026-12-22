package com.example.scapeandrunparasites.client.renderer.entity.misc;

import com.example.scapeandrunparasites.client.model.ModelSRP;
import com.example.scapeandrunparasites.client.model.entity.deterrent.nexus.ModelDodSIVH;
import com.example.scapeandrunparasites.client.model.entity.deterrent.nexus.ModelVenkrolSVBase;
import com.example.scapeandrunparasites.client.model.entity.deterrent.nexus.ModelVenkrolSVTop;
import com.example.scapeandrunparasites.entity.EntityBodyModel;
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

public class RenderEntityBodyModel extends EntityRenderer<EntityBodyModel> {
    protected ModelSRP<EntityBodyModel> MDODSIVH = new ModelDodSIVH();
   protected ModelSRP MVENKROLSVBASE = new ModelVenkrolSVBase();
   protected ModelSRP MVENKROLSVTOP = new ModelVenkrolSVTop();
    public static final ResourceLocation TDODSIVH = new ResourceLocation("srparasites:textures/entity/monster/dodsivh.png");
    public static final ResourceLocation STEXTURE = new ResourceLocation("srparasites:textures/entity/monster/sdodivhead.png");
   public static final ResourceLocation TVENKROLSVTOP = new ResourceLocation("srparasites:textures/entity/monster/venkrolsvtop.png");
   public static final ResourceLocation STEXTUREVENKROLSVTOP = new ResourceLocation("srparasites:textures/entity/monster/svenkrolsvtop.png");
   public static final ResourceLocation TVENKROLSVBASE = new ResourceLocation("srparasites:textures/entity/monster/venkrolsvbase.png");
   public static final ResourceLocation STEXTUREVENKROLSVBASE = new ResourceLocation("srparasites:textures/entity/monster/svenkrolsvbase.png");

    public RenderEntityBodyModel(EntityRendererManager manager) {
        super(manager);
    }

   protected ResourceLocation getEntityTexture(EntityBodyModel entity) {
      switch (entity.getSkin()) {
         case 0:
            return TDODSIVH;
         case 2:
            return TVENKROLSVBASE;
         case 3:
            return TVENKROLSVTOP;
         case 120:
            return STEXTURE;
         default:
            return TDODSIVH;
      }
   }

   public void doRender(EntityBodyModel entity, double x, double y, double z, float entityYaw, float partialTicks) {
      RenderSystem.pushMatrix();
      byte typePart = entity.getSkin();
      float f = this.interpolateRotation(entity.prevRenderYawOffset, entity.renderYawOffset, partialTicks);
      float f1 = this.interpolateRotation(entity.prevRotationYawHead, entity.rotationYawHead, partialTicks);
      float f2 = f1 - f;
      float f7 = entity.xRotO + (entity.xRot - entity.xRotO) * partialTicks;
      this.renderLivingAt(entity, x, y, z);
      float f8 = this.handleRotationFloat(entity, partialTicks);
      this.applyRotations(entity, f8, f, partialTicks);
      float f4 = this.prepareScale(entity, partialTicks);
      float f5 = 0.0F;
      float f6 = 0.0F;
      f5 = entity.prevLimbSwingAmount + (entity.limbSwingAmount - entity.prevLimbSwingAmount) * partialTicks;
      f6 = entity.limbSwing - entity.limbSwingAmount * (1.0F - partialTicks);
      RenderSystem.enableAlphaTest();
      switch (typePart) {
         case 0:
            this.MDODSIVH.setLivingAnimations(entity, f6, f5, partialTicks);
            this.MDODSIVH.setupAnim(f6, f5, f8, f2, f7, f4, entity);
            break;
         case 2:
            this.MVENKROLSVBASE.setLivingAnimations(entity, f6, f5, partialTicks);
            this.MVENKROLSVBASE.setupAnim(f6, f5, f8, f2, f7, f4, entity);
            break;
         case 3:
            this.MVENKROLSVTOP.setLivingAnimations(entity, f6, f5, partialTicks);
            this.MVENKROLSVTOP.setupAnim(f6, f5, f8, f2, f7, f4, entity);
            break;
         case 120:
            this.MDODSIVH.setLivingAnimations(entity, f6, f5, partialTicks);
            this.MDODSIVH.setupAnim(f6, f5, f8, f2, f7, f4, entity);
      }

      boolean flag = this.setDoRenderBrightness(entity, partialTicks);
      this.renderModel(entity, f6, f5, f8, f2, f7, f4);
      if (flag) {
         this.unsetBrightness();
      }

      RenderSystem.depthMask(true);
      RenderSystem.itemEntityTranslucentCull();
      RenderSystem.activeTexture(33985);
      RenderSystem.enableTexture();
      RenderSystem.activeTexture(33984);
      RenderSystem.enableCull();
      RenderSystem.popMatrix();
   }

    @Override
    public ResourceLocation getTextureLocation(EntityBodyModel entity) {
        switch (entity.getSkin()) {
            case 0:
                return TDODSIVH;
            case 120:
                return STEXTURE;
            default:
                return TDODSIVH;
        }
    }

    @Override
    public void render(EntityBodyModel entity, float entityYaw, float partialTicks, MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn) {
        this.renderBodyModel(entity, entityYaw, partialTicks, matrixStackIn, bufferIn, packedLightIn);
    }

    public void renderBodyModel(EntityBodyModel entity, float entityYaw, float partialTicks, MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn) {
        matrixStackIn.pushPose();
        boolean shouldSit = entity.isPassenger() && entity.getVehicle() != null && entity.getVehicle().shouldRiderSit();
        this.MDODSIVH.riding = shouldSit;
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

        this.MDODSIVH.prepareMobModel(entity, f6, f5, partialTicks);
        this.MDODSIVH.setupAnim(entity, f6, f5, f8, f2, f7);
        boolean visible = !entity.isInvisible();
        boolean translucent = !visible && !entity.isInvisibleTo(Minecraft.getInstance().player);
        if (!visible && !translucent) {
            matrixStackIn.popPose();
            return;
        }

        ResourceLocation texture = this.getTextureLocation(entity);
        RenderType renderType = translucent ? RenderType.itemEntityTranslucentCull(texture) : this.MDODSIVH.renderType(texture);
        int overlay = OverlayTexture.NO_OVERLAY;
        float modelAlpha = translucent ? 0.15F : 1.0F;
        IVertexBuilder ivertexbuilder = bufferIn.getBuffer(renderType);
        this.MDODSIVH.renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, overlay, 1.0F, 1.0F, 1.0F, modelAlpha);
        matrixStackIn.popPose();
    }

    protected void prepareScale(EntityBodyModel entitylivingbaseIn, MatrixStack matrixStackIn, float partialTicks) {
        matrixStackIn.scale(-1.0F, -1.0F, 1.0F);
        this.scale(entitylivingbaseIn, matrixStackIn, partialTicks);
        matrixStackIn.translate(0.0D, -1.501D, 0.0D);
    }

   protected void renderModel(EntityBodyModel entitylivingbaseIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
      boolean flag = this.isVisible(entitylivingbaseIn);
      boolean flag1 = !flag && !entitylivingbaseIn.isInvisibleTo(Minecraft.getInstance().player);
      if (flag || flag1) {
         if (!this.func_180548_c(entitylivingbaseIn)) {
            return;
         }

         if (flag1) {
            RenderSystem.func_187408_a(Profile.TRANSPARENT_MODEL);
         }

         switch (entitylivingbaseIn.getSkin()) {
            case 0:
               this.MDODSIVH.setupAnim(entitylivingbaseIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor);
               break;
            case 2:
               this.MVENKROLSVBASE.setupAnim(entitylivingbaseIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor);
               break;
            case 3:
               this.MVENKROLSVTOP.setupAnim(entitylivingbaseIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor);
               break;
            case 120:
               this.MDODSIVH.setupAnim(entitylivingbaseIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor);
         }

         if (flag1) {
            RenderSystem.func_187440_b(Profile.TRANSPARENT_MODEL);
         }
      }

   }

    protected void scale(EntityBodyModel entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
        // (no scaling in the 1.12 version)
    }

    protected float handleRotationFloat(EntityBodyModel livingBase, float partialTicks) {
        return (float)livingBase.tickCount + partialTicks;
    }

    protected void applyRotations(EntityBodyModel entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        matrixStackIn.mulPose(Vector3f.YP.rotationDegrees(180.0F - rotationYaw));
        if (entityLiving.hasCustomName()) {
            String s = TextFormatting.stripFormatting(entityLiving.getName().getString());
            if (s != null && ("Dinnerbone".equals(s) || "Grumm".equals(s))) {
                matrixStackIn.translate(0.0D, (double)(entityLiving.getBbHeight() + 0.1F), 0.0D);
                matrixStackIn.mulPose(Vector3f.ZP.rotationDegrees(180.0F));
            }
        }
    }
}
