package com.example.scapeandrunparasites.client.renderer.entity.abomination;

import com.example.scapeandrunparasites.client.model.entity.abomination.ModelAboBodies;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.abomination.EntityAboBodies;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderAboFaces extends RenderSRP<EntityAboBodies> {
   public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/abobodies.png");
   public static final ResourceLocation TEXTURE_FROZEN = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/test.png");

   public RenderAboFaces(EntityRendererManager manager) {
      super(manager, new ModelAboBodies(), 1.3F);
   }

   protected void preRenderCallback(EntityAboBodies entitylivingbaseIn, float partialTickTime) {
      float f = entitylivingbaseIn.getSelfeFlashIntensity(partialTickTime);
      float f1 = 1.0F + MathHelper.sin(f * 100.0F) * f * 0.01F;
      f = MathHelper.clamp(f, 0.0F, 1.0F);
      f *= f;
      f *= f;
      float f2 = (1.0F + f * 0.4F) * f1;
      float f3 = (1.0F + f * 0.1F) / f1;
      RenderSystem.scalef(f2, f3, f2);
   }

   protected ResourceLocation getEntityTexture(EntityAboBodies entity) {
      switch (entity.getSkin()) {
         case 120:
            return TEXTURE_FROZEN;
         default:
            return TEXTURES;
      }
   }
}
