package com.example.scapeandrunparasites.client.renderer.entity;

import com.example.scapeandrunparasites.entity.EntityToxicCloud;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RenderTCloud extends EntityRenderer<EntityToxicCloud> {
   private static final ResourceLocation EVOKER_ILLAGER_FANGS = new ResourceLocation("textures/entity/illager/fangs.png");

   public RenderTCloud(EntityRendererManager renderManagerIn) {
      super(renderManagerIn);
   }

   @Override
   public ResourceLocation getTextureLocation(EntityToxicCloud entity) {
      return EVOKER_ILLAGER_FANGS;
   }
}
