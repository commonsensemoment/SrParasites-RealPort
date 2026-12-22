package com.example.scapeandrunparasites.client.renderer.entity.crude;

import com.example.scapeandrunparasites.client.model.entity.crude.ModelInhooM;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.crude.EntityInhooM;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderInhooM extends RenderSRP<EntityInhooM> {

    public RenderInhooM(EntityRendererManager manager) {
        super(manager, new ModelInhooM(), 0.5F);
    }

   protected ResourceLocation getEntityTexture(EntityInhooM entity) {
      switch (entity.getSkin()) {
         case 120:
            return TEXTURE_FROZEN;
         default:
            return TEXTURES;
      }
   }

    @Override
    public ResourceLocation getTextureLocation(EntityInhooM entity) {
        return TEXTUREM;
    }
   public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/inhoom.png");
   public static final ResourceLocation TEXTURE_FROZEN = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/test.png");
}
