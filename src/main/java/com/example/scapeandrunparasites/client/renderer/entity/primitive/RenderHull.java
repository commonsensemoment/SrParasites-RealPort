package com.example.scapeandrunparasites.client.renderer.entity.primitive;

import com.example.scapeandrunparasites.client.model.entity.primitive.ModelHull;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityHull;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderHull extends RenderMalleable<EntityHull, ModelHull> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/hull.png");
    public static final ResourceLocation TEXTUREH = new ResourceLocation("srparasites:textures/entity/monster/hullh.png");
    private float secShadow = 0.8F;
    public static final ResourceLocation STEXTURE = new ResourceLocation("srparasites:textures/entity/monster/shull.png");
   public static final ResourceLocation FROZEN_TEXTURE = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/primitivemanducatorfrozen.png");

    public RenderHull(EntityRendererManager manager) {
        super(manager, new ModelHull(), 0.8F);
    }

    @Override
    protected void scale(EntityHull entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
        float f = entitylivingbaseIn.getSelfeFlashIntensity(partialTickTime);
        float f1 = 1.0F + MathHelper.sin(f * 100.0F) * f * 0.01F;
        f = MathHelper.clamp(f, 0.0F, 1.0F);
        f *= f;
        f *= f;
        float f2 = (1.0F + f * 0.4F) * f1;
        float f3 = (1.0F + f * 0.1F) / f1;
        matrixStackIn.scale(f2, f3, f2);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityHull entity) {
        switch (entity.getSkin()) {
            case 7:
                return TEXTUREH;
            case 120:
                return STEXTURE;
            default:
                return TEXTURES;
        }
    }

    @Override
    protected void setupRotations(EntityHull entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }

    @Override
    protected boolean isBodyVisible(EntityHull entity) {
        // 1.12 drew "stealth" (getSSS) hulls through the translucent path; vanilla's invisible-entity path (alpha 0.15) is used here
        return !entity.getSSS() && super.isBodyVisible(entity);
    }
}
