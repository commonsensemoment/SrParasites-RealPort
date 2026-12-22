package com.example.scapeandrunparasites.client.renderer.entity.inborn;

import com.example.scapeandrunparasites.client.model.entity.inborn.ModelViin;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityViin;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderViin extends RenderSRP<EntityViin> {
   public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/lice.png");

   public RenderViin(EntityRendererManager manager) {
      super(manager, new ModelViin(), 0.5F);
   }

   protected ResourceLocation getEntityTexture(EntityViin entity) {
      return TEXTURES;
   }

   protected void applyRotations(EntityViin entityLiving, float ageInTicks, float rotationYaw, float partialTicks) {
      super.setupRotations(entityLiving, ageInTicks, rotationYaw, partialTicks);
   }
}
