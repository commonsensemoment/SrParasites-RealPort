package com.example.scapeandrunparasites.client.renderer.entity.pure.preeminent;

import com.example.scapeandrunparasites.client.model.entity.pure.preeminent.ModelVesta;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.client.renderer.entity.layer.LayerSnow;
import com.example.scapeandrunparasites.entity.monster.pure.preeminent.EntityVesta;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderVesta extends RenderMalleable<EntityVesta, ModelVesta> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/vesta.png");
    public static final ResourceLocation TEXTURE1 = new ResourceLocation("srparasites:textures/entity/monster/vestare.png");

    public RenderVesta(EntityRendererManager manager) {
        super(manager, new ModelVesta(), 1.3F);
        this.addLayer(new LayerSnow<>(this, new ResourceLocation("srparasites:textures/entity/layer/vestasnow.png"), 1.01, 1.001, 1.01));
    }

    @Override
    protected void scale(EntityVesta entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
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
    public ResourceLocation getTextureLocation(EntityVesta entity) {
        switch (entity.getSkin()) {
            case 1:
                return TEXTURE1;
            default:
                return TEXTURES;
        }
    }

    @Override
    protected void setupRotations(EntityVesta entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
