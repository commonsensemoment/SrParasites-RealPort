package com.example.scapeandrunparasites.client.renderer.entity.pure;

import com.example.scapeandrunparasites.client.model.entity.pure.ModelRond;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.pure.EntityRond;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderRond extends RenderMalleable<EntityRond> {
   public static final ResourceLocation TEXTURE = new ResourceLocation("srparasites:textures/entity/monster/rond.png");

   public RenderRond(EntityRendererManager manager) {
      super(manager, new ModelRond(), 0.5F);
   }

   protected void preRenderCallback(EntityRond entitylivingbaseIn, float partialTickTime) {
      float f = entitylivingbaseIn.getSelfeFlashIntensity(partialTickTime);
      float f1 = 1.0F + MathHelper.sin(f * 100.0F) * f * 0.01F;
      f = MathHelper.clamp(f, 0.0F, 1.0F);
      f *= f;
      f *= f;
      float f2 = (1.0F + f * 0.4F) * f1;
      float f3 = (1.0F + f * 0.1F) / f1;
      RenderSystem.scalef(f2, f3, f2);
   }

   protected ResourceLocation getEntityTexture(EntityRond entity) {
      switch (entity.getSkin()) {
         default:
            return TEXTURE;
      }
   }

   protected void applyRotations(EntityRond entityLiving, float ageInTicks, float rotationYaw, float partialTicks) {
      super.setupRotations(entityLiving, ageInTicks, rotationYaw, partialTicks);
   }
}
