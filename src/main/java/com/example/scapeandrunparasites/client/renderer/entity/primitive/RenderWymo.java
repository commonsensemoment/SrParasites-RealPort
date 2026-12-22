package com.example.scapeandrunparasites.client.renderer.entity.primitive;

import com.example.scapeandrunparasites.client.model.entity.primitive.ModelWymo;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityWymo;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderWymo extends RenderMalleable<EntityWymo, ModelWymo> {

    public RenderWymo(EntityRendererManager manager) {
        super(manager, new ModelWymo(), 0.0F);
    }

   protected ResourceLocation getEntityTexture(EntityWymo entity) {
      return TEXTUREH;
   }

   protected void preRenderCallback(EntityWymo entitylivingbaseIn, float partialTickTime) {
      float xx = 1.0F;
      float yy = 1.0F;
      switch (entitylivingbaseIn.getBodyNumber()) {
         case 1:
            xx = 1.23F;
            yy = 1.23F;
            break;
         case 2:
            xx = 1.47F;
            yy = 1.47F;
            break;
         case 3:
            xx = 1.23F;
            yy = 1.27F;
            break;
         case 4:
            xx = 1.05F;
            yy = 1.17F;
      }

      float f = entitylivingbaseIn.getSelfeFlashIntensity(partialTickTime);
      float f1 = 1.0F + MathHelper.sin(f * 100.0F) * f * 0.01F;
      f = MathHelper.clamp(f, 0.0F, 1.0F);
      f *= f;
      f *= f;
      float f2 = (1.0F + f * 0.4F) * f1;
      float f3 = (1.0F + f * 0.1F) / f1;
      RenderSystem.scalef(xx * f2, yy * f3, f2);
   }

    @Override
    protected void scale(EntityWymo entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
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
    public ResourceLocation getTextureLocation(EntityWymo entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityWymo entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
   public static final ResourceLocation TEXTUREH = new ResourceLocation("srparasites:textures/entity/monster/wymo.png");
   public static final ResourceLocation FROZEN_TEXTURE = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/primitivetozoonfrozen.png");
}
