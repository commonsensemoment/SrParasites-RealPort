/*package com.example.scapeandrunparasites.client.renderer.entity.inborn;

import com.example.scapeandrunparasites.client.model.entity.inborn.ModelLesh;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderLesh extends MobRenderer<EntityLesh, ModelLesh> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/lesh.png");

    public RenderLesh(EntityRendererManager manager) {
        super(manager, new ModelLesh(), 0.2F);
    }

    @Override
    protected void scale(EntityLesh entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
        float ff = entitylivingbaseIn.getSelfeFlashIntensityS();
        float f = entitylivingbaseIn.getSelfeFlashIntensity(partialTickTime);
        float f1 = 1.0F + MathHelper.sin(f * 100.0F) * f * 0.01F;
        f = MathHelper.clamp(f, 0.0F, 1.0F);
        f *= f;
        f *= f;
        float f2 = (1.0F + f * 0.4F) * f1;
        float f3 = (1.0F + f * 0.1F) / f1;
        matrixStackIn.scale(ff * f2, ff * f3, ff * f2);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityLesh entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityLesh entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
*/