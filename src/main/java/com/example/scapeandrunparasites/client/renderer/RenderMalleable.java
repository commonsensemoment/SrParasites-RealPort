package com.example.scapeandrunparasites.client.renderer;

import com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class RenderMalleable<T extends EntityPMalleable, M extends EntityModel<T>> extends MobRenderer<T, M> {
   public RenderMalleable(EntityRendererManager rendermanagerIn, M modelbaseIn, float shadowsizeIn) {
      super(rendermanagerIn, modelbaseIn, shadowsizeIn);
   }

   public ResourceLocation getGlowTexture(ResourceLocation base) {
      String path = base.getPath();
      int ind = path.lastIndexOf(46);
      return new ResourceLocation(base.getNamespace(), path.substring(0, ind) + "_glow" + path.substring(ind));
   }

   public ResourceLocation getBaseTexture(T entitylivingbaseIn) {
      return this.getTextureLocation(entitylivingbaseIn);
   }
}
