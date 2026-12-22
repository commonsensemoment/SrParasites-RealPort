package com.example.scapeandrunparasites.client.renderer.entity.primitive;

import com.example.scapeandrunparasites.client.model.entity.primitive.ModelGim;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityGim;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderGim extends RenderMalleable<EntityGim> {
   public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/gim.png");
   public static final ResourceLocation FROZEN_TEXTURE = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/primitiveviscerafrozen.png");

   public RenderGim(EntityRendererManager manager) {
      super(manager, new ModelGim(), 1.0F);
   }

   protected void preRenderCallback(EntityGim entitylivingbaseIn, float partialTickTime) {
      float f = entitylivingbaseIn.getSelfeFlashIntensity(partialTickTime);
      float f1 = 1.0F + MathHelper.sin(f * 100.0F) * f * 0.01F;
      f = MathHelper.clamp(f, 0.0F, 1.0F);
      f *= f;
      f *= f;
      float f2 = (1.0F + f * 0.4F) * f1;
      float f3 = (1.0F + f * 0.1F) / f1;
      RenderSystem.scalef(f2, f3, f2);
   }

   protected ResourceLocation getEntityTexture(EntityGim entity) {
      return TEXTURES;
   }

   protected void applyRotations(EntityGim entityLiving, float ageInTicks, float rotationYaw, float partialTicks) {
      super.setupRotations(entityLiving, ageInTicks, rotationYaw, partialTicks);
   }
}
