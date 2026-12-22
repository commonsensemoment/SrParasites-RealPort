package com.example.scapeandrunparasites.client.renderer.entity;

import com.example.scapeandrunparasites.entity.EntityHitbox;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class HitboxNoRender extends Render<EntityHitbox> {
   public HitboxNoRender(EntityRendererManager renderManager) {
      super(renderManager);
   }

   @Nullable
   protected ResourceLocation getEntityTexture(EntityHitbox entity) {
      return null;
   }
}
