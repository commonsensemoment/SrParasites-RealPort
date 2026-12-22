package com.example.scapeandrunparasites.client.renderer.entity.infected;

import com.example.scapeandrunparasites.client.model.entity.infected.ModelInfEnderman;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfEnderman;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderInfEnderman extends RenderSRP<EntityInfEnderman> {
    public static final ResourceLocation TEXTURE = new ResourceLocation("srparasites:textures/entity/monster/infenderman.png");
   public static final ResourceLocation TEXTURE_1 = new ResourceLocation("srparasites:textures/entity/monster/infenderman1.png");
   public static final ResourceLocation TEXTURE_ARIRAL = new ResourceLocation("srparasites:textures/entity/monster/infenderman_ariral.png");

    public RenderInfEnderman(EntityRendererManager manager) {
        super(manager, new ModelInfEnderman(), 0.5F);
    }

   protected ResourceLocation getEntityTexture(EntityInfEnderman entity) {
      if (entity.isAriral()) {
         return TEXTURE_ARIRAL;
      } else {
         return entity.getTextureVariant() == 1 ? TEXTURE_1 : TEXTURE;
      }
   }

    @Override
    protected void scale(EntityInfEnderman entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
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
    public ResourceLocation getTextureLocation(EntityInfEnderman entity) {
        return TEXTURE;
    }

    @Override
    protected void setupRotations(EntityInfEnderman entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
