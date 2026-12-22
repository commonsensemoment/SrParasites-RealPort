package com.example.scapeandrunparasites.client.renderer.entity.adapted;

import com.example.scapeandrunparasites.client.model.entity.adapted.ModelWymoAdapted;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityWymoAdapted;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderWymoAdapted extends RenderMalleable<EntityWymoAdapted> {
   public static final ResourceLocation TEXTUREH = new ResourceLocation("srparasites:textures/entity/monster/wymoa.png");
   public static final ResourceLocation TEXTURE_FROZEN = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/test.png");

   public RenderWymoAdapted(EntityRendererManager manager) {
      super(manager, new ModelWymoAdapted(), 0.0F);
   }

   protected ResourceLocation getEntityTexture(EntityWymoAdapted entity) {
      switch (entity.getSkin()) {
         case 120:
            return TEXTURE_FROZEN;
         default:
            return TEXTUREH;
      }
   }

   protected void preRenderCallback(EntityWymoAdapted entitylivingbaseIn, float partialTickTime) {
      float xx = 1.1F;
      float yy = 1.1F;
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
}
