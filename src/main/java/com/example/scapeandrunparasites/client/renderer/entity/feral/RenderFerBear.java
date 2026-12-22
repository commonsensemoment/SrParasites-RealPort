package com.example.scapeandrunparasites.client.renderer.entity.feral;

import com.example.scapeandrunparasites.client.model.entity.feral.ModelFerBear;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerBear;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderFerBear extends RenderSRP<EntityFerBear> {
    public static final ResourceLocation TEXTURE = new ResourceLocation("srparasites:textures/entity/monster/ferbear.png");
   public static final ResourceLocation TEXTURE_FROZEN = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/test.png");

    public RenderFerBear(EntityRendererManager manager) {
        super(manager, new ModelFerBear(), 0.5F);
    }

   protected ResourceLocation getEntityTexture(EntityFerBear entity) {
      switch (entity.getSkin()) {
         case 120:
            return TEXTURE_FROZEN;
         default:
            return TEXTURE;
      }
   }

    @Override
    protected void scale(EntityFerBear entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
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
    public ResourceLocation getTextureLocation(EntityFerBear entity) {
        return TEXTURE;
    }

    @Override
    protected void setupRotations(EntityFerBear entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
