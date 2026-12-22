package com.example.scapeandrunparasites.client.renderer.entity.primitive;

import com.example.scapeandrunparasites.client.model.entity.primitive.ModelLum;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityLum;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderLum extends RenderMalleable<EntityLum, ModelLum> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/lum.png");
    public static final ResourceLocation TEXTUREH = new ResourceLocation("srparasites:textures/entity/monster/lumh.png");
    public static final ResourceLocation STEXTURE = new ResourceLocation("srparasites:textures/entity/monster/slum.png");
   public static final ResourceLocation FROZEN_TEXTURE = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/primitivedevourerfrozen.png");

    public RenderLum(EntityRendererManager manager) {
        super(manager, new ModelLum(), 0.8F);
    }

    @Override
    protected void scale(EntityLum entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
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
    public ResourceLocation getTextureLocation(EntityLum entity) {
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
    protected void setupRotations(EntityLum entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
