package com.example.scapeandrunparasites.client.renderer.entity.focused;

import com.example.scapeandrunparasites.client.model.entity.focused.ModelShycoFocused;
import com.example.scapeandrunparasites.client.renderer.RenderCosmical;
import com.example.scapeandrunparasites.entity.monster.focused.EntityShycoFocused;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderShycoFocused extends RenderCosmical<EntityShycoFocused> {
   public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/shycof.png");
   public static final ResourceLocation TEXTURESEC = new ResourceLocation("srparasites:textures/entity/monster/testb.png");

   public RenderShycoFocused(EntityRendererManager manager) {
      super(manager, new ModelShycoFocused(), 0.5F);
   }

   protected ResourceLocation getEntityTexture(EntityShycoFocused entity) {
      return TEXTURES;
   }

   protected ResourceLocation getEntityTextureCosmical(EntityShycoFocused entity) {
      return TEXTURESEC;
   }
}
