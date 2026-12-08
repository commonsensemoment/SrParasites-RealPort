package com.example.scapeandrunparasites.client.renderer.entity.pure;

import com.example.scapeandrunparasites.client.model.entity.pure.ModelFlog;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.pure.EntityFlog;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderFlog extends RenderMalleable<EntityFlog, ModelFlog> {
    public static final ResourceLocation TEXTURE = new ResourceLocation("srparasites:textures/entity/monster/flog.png");
    public static final ResourceLocation TEXTUREV = new ResourceLocation("srparasites:textures/entity/monster/flogv.png");
    public static final ResourceLocation TEXTUREB = new ResourceLocation("srparasites:textures/entity/monster/flogb.png");
    public static final ResourceLocation TEXTUREH = new ResourceLocation("srparasites:textures/entity/monster/flogh.png");

    public RenderFlog(EntityRendererManager manager) {
        super(manager, new ModelFlog(), 0.5F);
    }

    @Override
    protected void scale(EntityFlog entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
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
    public ResourceLocation getTextureLocation(EntityFlog entity) {
        switch (entity.getSkin()) {
            case 5:
                return TEXTUREV;
            case 6:
                return TEXTUREB;
            case 7:
                return TEXTUREH;
            default:
                return TEXTURE;
        }
    }

    @Override
    protected void setupRotations(EntityFlog entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
