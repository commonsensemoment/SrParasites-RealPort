package com.example.scapeandrunparasites.client.renderer.entity.infected;

import com.example.scapeandrunparasites.client.model.entity.infected.ModelInfBear;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfBear;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderInfBear extends RenderSRP<EntityInfBear> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/infbear.png");

    public RenderInfBear(EntityRendererManager manager) {
        super(manager, new ModelInfBear(), 0.7F);
    }

    @Override
    protected void scale(EntityInfBear entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
        float f = entitylivingbaseIn.getSelfeFlashIntensity(partialTickTime);
        float ff = entitylivingbaseIn.getSelfeFlashIntensity2();
        float f1 = 1.0F + MathHelper.sin(f * 100.0F) * f * 0.01F;
        f = MathHelper.clamp(f, 0.0F, 1.0F);
        f *= f;
        f *= f;
        float f2 = (1.0F + f * 0.4F) * f1;
        float f3 = (1.0F + f * 0.1F) / f1;
        matrixStackIn.scale(1.2F * f2, 1.2F * ff * f3, 1.2F * f2);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityInfBear entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityInfBear entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
