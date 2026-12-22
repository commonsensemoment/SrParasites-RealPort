package com.example.scapeandrunparasites.client.renderer.entity.hijacked;

import com.example.scapeandrunparasites.client.model.entity.hijacked.ModelHiBlaze;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.hijacked.EntityHiBlaze;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderHiBlaze extends RenderSRP<EntityHiBlaze> {
   public static final ResourceLocation TEXTURE = new ResourceLocation("srparasites:textures/entity/monster/hiblaze.png");

   public RenderHiBlaze(EntityRendererManager manager) {
      super(manager, new ModelHiBlaze(), 0.6F);
   }

   protected ResourceLocation getEntityTexture(EntityHiBlaze entity) {
      return TEXTURE;
   }

   protected void applyRotations(EntityHiBlaze entityLiving, float ageInTicks, float rotationYaw, float partialTicks) {
      super.setupRotations(entityLiving, ageInTicks, rotationYaw, partialTicks);
   }
}
