package com.example.scapeandrunparasites.client.renderer.entity.infected;

import com.example.scapeandrunparasites.client.model.entity.infected.ModelInfHuman;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfHuman;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderInfHuman extends RenderSRP<EntityInfHuman> {

    public RenderInfHuman(EntityRendererManager manager) {
        super(manager, new ModelInfHuman(), 0.5F);
    }

   protected void preRenderCallback(EntityInfHuman entity, float partialTickTime) {
      float f = entity.getSelfeFlashIntensity(partialTickTime);
      float ff = entity.getSelfeFlashIntensity2();
      float f1 = 1.0F + MathHelper.sin(f * 100.0F) * f * 0.01F;
      f = MathHelper.clamp(f, 0.0F, 1.0F);
      f *= f;
      f *= f;
      float f2 = (1.0F + f * 0.4F) * f1;
      float f3 = (1.0F + f * 0.1F) / f1;
      RenderSystem.scalef(f2, ff * f3, f2);
   }

   protected ResourceLocation getEntityTexture(EntityInfHuman entity) {
      if (entity.hasCustomName() && "Kim".equalsIgnoreCase(entity.getCustomName())) {
         return TEXTURE_KIM;
      } else {
         switch (entity.getSkin()) {
            case 1:
               return TEXTURE_ALT;
            case 2:
               return TEXTURE_EATEN;
            case 3:
               return TEXTURE_FLOOD;
            case 120:
               return TEXTURE_FROZEN;
            default:
               return TEXTURE_DEFAULT;
         }
      }
   }

    @Override
    protected void scale(EntityInfHuman entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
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
    public ResourceLocation getTextureLocation(EntityInfHuman entity) {
        switch (entity.getSkin()) {
            case 1:
                return TEXTURE1;
            case 2:
                return TEXTURE;
            case 10:
                return TEXTURE3;
            default:
                return TEXTURE;
        }
    }

    @Override
    protected void setupRotations(EntityInfHuman entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
   private static final ResourceLocation TEXTURE_DEFAULT = new ResourceLocation("srparasites:textures/entity/monster/human.png");
   private static final ResourceLocation TEXTURE_ALT = new ResourceLocation("srparasites:textures/entity/monster/human1.png");
   private static final ResourceLocation TEXTURE_FROZEN = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/humanfrozen.png");
   private static final ResourceLocation TEXTURE_EATEN = new ResourceLocation("srparasites:textures/entity/monster/humaneaten.png");
   private static final ResourceLocation TEXTURE_FLOOD = new ResourceLocation("srparasites:textures/entity/monster/humanflood.png");
   private static final ResourceLocation TEXTURE_KIM = new ResourceLocation("srparasites:textures/entity/monster/humanforge.png");
}
