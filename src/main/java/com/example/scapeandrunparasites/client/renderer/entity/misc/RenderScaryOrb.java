package com.example.scapeandrunparasites.client.renderer.entity.misc;

import com.example.scapeandrunparasites.client.model.ModelSRP;
import com.example.scapeandrunparasites.client.model.entity.misc.ModelScaryOrb;
import com.example.scapeandrunparasites.entity.EntityScaryOrb;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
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

public class RenderScaryOrb extends EntityRenderer<EntityScaryOrb> {
    protected ModelSRP<EntityScaryOrb> mainModel2 = new ModelScaryOrb();
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/orb.png");

    public RenderScaryOrb(EntityRendererManager manager) {
        super(manager);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityScaryOrb entity) {
        return TEXTURES;
    }

    @Override
    public void render(EntityScaryOrb entity, float entityYaw, float partialTicks, MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn) {
        super.render(entity, entityYaw, partialTicks, matrixStackIn, bufferIn, packedLightIn);
        this.renderCosmical(entity, entityYaw, partialTicks, matrixStackIn, bufferIn, packedLightIn);
    }

    public void renderCosmical(EntityScaryOrb entity, float entityYaw, float partialTicks, MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn) {
        matrixStackIn.pushPose();
        boolean shouldSit = entity.isPassenger() && entity.getVehicle() != null && entity.getVehicle().shouldRiderSit();
        this.mainModel2.riding = shouldSit;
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

        this.mainModel2.prepareMobModel(entity, f6, f5, partialTicks);
        this.mainModel2.setupAnim(entity, f6, f5, f8, f2, f7);
        this.mainModel2.setRotationAnglesCosmical(entity, f6, f5, f8, f2, f7);
        ResourceLocation texture = this.getTextureLocation(entity);
        RenderType renderType = RenderType.entityTranslucent(texture);
        int overlay = OverlayTexture.NO_OVERLAY;
        float modelAlpha = 0.35F;
        IVertexBuilder ivertexbuilder = bufferIn.getBuffer(renderType);
        this.mainModel2.renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, overlay, 1.0F, 1.0F, 1.0F, modelAlpha);
        matrixStackIn.popPose();
    }

    protected void prepareScale(EntityScaryOrb entitylivingbaseIn, MatrixStack matrixStackIn, float partialTicks) {
        matrixStackIn.scale(-1.0F, -1.0F, 1.0F);
        this.scale(entitylivingbaseIn, matrixStackIn, partialTicks);
        matrixStackIn.translate(0.0D, -1.501D, 0.0D);
    }

    protected void scale(EntityScaryOrb entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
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

    protected float handleRotationFloat(EntityScaryOrb livingBase, float partialTicks) {
        return (float)livingBase.tickCount + partialTicks;
    }

    protected void applyRotations(EntityScaryOrb entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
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
