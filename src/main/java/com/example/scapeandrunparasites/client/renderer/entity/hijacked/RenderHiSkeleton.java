package com.example.scapeandrunparasites.client.renderer.entity.hijacked;

import com.example.scapeandrunparasites.client.model.entity.hijacked.ModelHiSkeleton;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.hijacked.EntityHiSkeleton;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderHiSkeleton extends RenderSRP<EntityHiSkeleton> {
   public static final ResourceLocation TEXTURE = new ResourceLocation("srparasites:textures/entity/monster/hiskeleton.png");

   public RenderHiSkeleton(EntityRendererManager manager) {
      super(manager, new ModelHiSkeleton(), 0.6F);
   }

   protected ResourceLocation getEntityTexture(EntityHiSkeleton entity) {
      return TEXTURE;
   }

   protected void applyRotations(EntityHiSkeleton entityLiving, float ageInTicks, float rotationYaw, float partialTicks) {
      super.setupRotations(entityLiving, ageInTicks, rotationYaw, partialTicks);
   }
}
