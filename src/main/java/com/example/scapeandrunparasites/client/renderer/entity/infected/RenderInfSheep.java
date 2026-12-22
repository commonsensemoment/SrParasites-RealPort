package com.example.scapeandrunparasites.client.renderer.entity.infected;

import com.example.scapeandrunparasites.client.model.entity.infected.ModelInfSheep;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfSheep;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderInfSheep extends RenderSRP<EntityInfSheep> {

    public RenderInfSheep(EntityRendererManager manager) {
        super(manager, new ModelInfSheep(), 0.5F);
    }

   protected ResourceLocation getEntityTexture(EntityInfSheep entity) {
      switch (entity.getTextureVariant()) {
         case 1:
            return TEX_GREY;
         case 2:
            return TEX_BLACK;
         default:
            return TEX_WHITE;
      }
   }

    @Override
    protected void scale(EntityInfSheep entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
        float f = entitylivingbaseIn.getSelfeFlashIntensity(partialTickTime);
        float ff = entitylivingbaseIn.getSelfeFlashIntensity2();
        float f1 = 1.0F + MathHelper.sin(f * 100.0F) * f * 0.01F;
        f = MathHelper.clamp(f, 0.0F, 1.0F);
        f *= f;
        f *= f;
        float f2 = (1.0F + f * 0.4F) * f1;
        float f3 = (1.0F + f * 0.1F) / f1;
        matrixStackIn.scale(f2, ff * f3, f2);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityInfSheep entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityInfSheep entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
   private static final ResourceLocation TEX_WHITE = new ResourceLocation("srparasites", "textures/entity/monster/sheep.png");
   private static final ResourceLocation TEX_GREY = new ResourceLocation("srparasites", "textures/entity/monster/sheep_grey.png");
   private static final ResourceLocation TEX_BLACK = new ResourceLocation("srparasites", "textures/entity/monster/sheep_black.png");
}
