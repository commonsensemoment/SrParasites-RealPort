package com.example.scapeandrunparasites.client.renderer.entity.pure;

import com.example.scapeandrunparasites.client.model.entity.pure.ModelOrch;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.pure.EntityOrch;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderOrch extends RenderMalleable<EntityOrch, ModelOrch> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/orch.png");
    public static final ResourceLocation TEXTURESP = new ResourceLocation("srparasites:textures/entity/monster/orchsp1.png");
    public static final ResourceLocation TEXTUREH = new ResourceLocation("srparasites:textures/entity/monster/orchh.png");

    public RenderOrch(EntityRendererManager manager) {
        super(manager, new ModelOrch(), 1.2F);
    }

    @Override
    protected void scale(EntityOrch entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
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
    public ResourceLocation getTextureLocation(EntityOrch entity) {
        switch (entity.getSkin()) {
            case 1:
                return TEXTURESP;
            case 7:
                return TEXTUREH;
            default:
                return TEXTURES;
        }
    }

    @Override
    protected void setupRotations(EntityOrch entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
