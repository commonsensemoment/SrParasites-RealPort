package com.example.scapeandrunparasites.client.renderer.entity.pure;

import com.example.scapeandrunparasites.client.model.entity.pure.ModelAlafha;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityBano;
import com.example.scapeandrunparasites.entity.monster.pure.EntityAlafha;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderAlafha extends RenderMalleable<EntityAlafha, ModelAlafha> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/alafha.png");
    public static final ResourceLocation TEXTUREH = new ResourceLocation("srparasites:textures/entity/monster/alafhah.png");

    public RenderAlafha(EntityRendererManager manager) {
        super(manager, new ModelAlafha(), 1.3F);
    }

    @Override
    protected void scale(EntityBano entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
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
    public ResourceLocation getTextureLocation(EntityAlafha entity) {
        switch (entity.getSkin()) {
            case 7:
                return TEXTUREH;
            default:
                return TEXTURES;
        }
    }

    @Override
    protected void setupRotations(EntityAlafha entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
