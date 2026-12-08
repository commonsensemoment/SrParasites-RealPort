package com.example.scapeandrunparasites.client.renderer.entity.crude;

import com.example.scapeandrunparasites.client.model.entity.crude.ModelCruxA;
import com.example.scapeandrunparasites.entity.monster.crude.EntityCrux;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderCrux extends MobRenderer<EntityCrux, ModelCruxA> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/cruxa.png");

    public RenderCrux(EntityRendererManager manager) {
        super(manager, new ModelCruxA(), 1.3F);
    }

    @Override
    protected void scale(EntityCrux entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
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
    public ResourceLocation getTextureLocation(EntityCrux entity) {
        return TEXTURES;
    }
}
