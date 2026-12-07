package com.example.scapeandrunparasites.client.renderer.entity;

import com.example.scapeandrunparasites.entity.EntityParasiticScent;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RenderScent extends EntityRenderer<EntityParasiticScent> {
   private static final ResourceLocation EVOKER_ILLAGER_FANGS = new ResourceLocation("textures/entity/illager/fangs.png");

   public RenderScent(EntityRendererManager renderManagerIn) {
      super(renderManagerIn);
   }

   @Override
   public ResourceLocation getTextureLocation(EntityParasiticScent entity) {
      return EVOKER_ILLAGER_FANGS;
   }
}
