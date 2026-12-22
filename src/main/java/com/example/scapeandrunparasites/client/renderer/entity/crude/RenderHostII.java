package com.example.scapeandrunparasites.client.renderer.entity.crude;

import com.example.scapeandrunparasites.client.model.entity.crude.ModelHostII;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.crude.EntityHostII;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderHostII extends RenderMalleable<EntityHostII, ModelHostII> {
    public static final ResourceLocation TEXTUREM = new ResourceLocation("srparasites:textures/entity/monster/hostii.png");
   public static final ResourceLocation TEXTURE_FROZEN = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/test.png");

    public RenderHostII(EntityRendererManager manager) {
        super(manager, new ModelHostII(), 0.0F);
    }

   protected ResourceLocation getEntityTexture(EntityHostII entity) {
      switch (entity.getSkin()) {
         case 120:
            return TEXTURE_FROZEN;
         default:
            return TEXTUREM;
      }
   }

    @Override
    public ResourceLocation getTextureLocation(EntityHostII entity) {
        return TEXTUREM;
    }
}
