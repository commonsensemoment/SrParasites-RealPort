package com.example.scapeandrunparasites.client.renderer.entity.feral;

import com.example.scapeandrunparasites.client.model.entity.feral.ModelFerWolf;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerWolf;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderFerWolf extends RenderSRP<EntityFerWolf> {
   public static final ResourceLocation TEXTURE = new ResourceLocation("srparasites:textures/entity/monster/ferwolf.png");

   public RenderFerWolf(EntityRendererManager manager) {
      super(manager, new ModelFerWolf(), 0.5F);
   }

   protected void preRenderCallback(EntityFerWolf entitylivingbaseIn, float partialTickTime) {
      float f = entitylivingbaseIn.getSelfeFlashIntensity(partialTickTime);
      float f1 = 1.0F + MathHelper.sin(f * 100.0F) * f * 0.01F;
      f = MathHelper.clamp(f, 0.0F, 1.0F);
      f *= f;
      f *= f;
      float f2 = (1.0F + f * 0.4F) * f1;
      float f3 = (1.0F + f * 0.1F) / f1;
      RenderSystem.scalef(f2, f3, f2);
   }

   protected ResourceLocation getEntityTexture(EntityFerWolf entity) {
      return TEXTURE;
   }

   protected void applyRotations(EntityFerWolf entityLiving, float ageInTicks, float rotationYaw, float partialTicks) {
      super.setupRotations(entityLiving, ageInTicks, rotationYaw, partialTicks);
   }
}
