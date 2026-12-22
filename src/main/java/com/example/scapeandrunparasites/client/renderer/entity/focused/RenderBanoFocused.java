package com.example.scapeandrunparasites.client.renderer.entity.focused;

import com.example.scapeandrunparasites.client.model.entity.focused.ModelBanoFocused;
import com.example.scapeandrunparasites.client.renderer.RenderCosmical;
import com.example.scapeandrunparasites.entity.monster.focused.EntityBanoFocused;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderBanoFocused extends RenderCosmical<EntityBanoFocused> {
   public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/banof.png");
   public static final ResourceLocation TEXTURESEC = new ResourceLocation("srparasites:textures/entity/monster/testb.png");

   public RenderBanoFocused(EntityRendererManager manager) {
      super(manager, new ModelBanoFocused(), 0.5F);
   }

   protected ResourceLocation getEntityTexture(EntityBanoFocused entity) {
      return TEXTURES;
   }

   protected ResourceLocation getEntityTextureCosmical(EntityBanoFocused entity) {
      return TEXTURESEC;
   }
}
