package com.example.scapeandrunparasites.client.renderer.entity.misc;

import com.example.scapeandrunparasites.client.model.ModelSRP;
import com.example.scapeandrunparasites.client.model.entity.deterrent.nexus.ModelDodSIVH;
import com.example.scapeandrunparasites.entity.EntityBodyModel;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.LivingRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraft.util.text.TextFormatting;

public class RenderEntityBodyModel extends EntityRenderer<EntityBodyModel> {
    protected ModelSRP<EntityBodyModel> MDODSIVH = new ModelDodSIVH();
    public static final ResourceLocation TDODSIVH = new ResourceLocation("srparasites:textures/entity/monster/dodsivh.png");
    public static final ResourceLocation STEXTURE = new ResourceLocation("srparasites:textures/entity/monster/sdodivhead.png");

    public RenderEntityBodyModel(EntityRendererManager manager) {
        super(manager);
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
        float f = MathHelper.rotLerp(partialTicks, entity.yBodyRotO, entity.yBodyRot);
        float f1 = MathHelper.rotLerp(partialTicks, entity.yHeadRotO, entity.yHeadRot);
        float f2 = f1 - f;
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
        if (!entity.isPassenger()) {
            f5 = MathHelper.lerp(partialTicks, entity.animationSpeedOld, entity.animationSpeed);
            f6 = entity.animationPosition - entity.animationSpeed * (1.0F - partialTicks);
            if (f5 > 1.0F) {
                f5 = 1.0F;
            }

            f2 = f1 - f;
        }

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
        int overlay = LivingRenderer.getOverlayCoords(entity, 0.0F);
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
