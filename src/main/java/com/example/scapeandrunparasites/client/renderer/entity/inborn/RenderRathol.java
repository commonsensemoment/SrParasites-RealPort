package com.example.scapeandrunparasites.client.renderer.entity.inborn;

import com.example.scapeandrunparasites.client.model.entity.inborn.ModelRathol;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityRathol;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderRathol extends MobRenderer<EntityRathol, ModelRathol> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/rathol.png");
    public static final ResourceLocation TEXTURES1 = new ResourceLocation("srparasites:textures/entity/monster/ratholone.png");
    public static final ResourceLocation STEXTURE = new ResourceLocation("srparasites:textures/entity/monster/srathol.png");

    public RenderRathol(EntityRendererManager manager) {
        super(manager, new ModelRathol(), 1.2F);
    }

    @Override
    protected void scale(EntityRathol entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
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
    public ResourceLocation getTextureLocation(EntityRathol entity) {
        switch (entity.getSkin()) {
            case 1:
                return TEXTURES1;
            case 120:
                return STEXTURE;
            default:
                return TEXTURES;
        }
    }

    @Override
    protected void setupRotations(EntityRathol entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
