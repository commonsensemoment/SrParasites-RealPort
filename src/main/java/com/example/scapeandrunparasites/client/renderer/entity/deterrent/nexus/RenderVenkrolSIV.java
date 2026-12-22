package com.example.scapeandrunparasites.client.renderer.entity.deterrent.nexus;

import com.example.scapeandrunparasites.client.model.entity.deterrent.nexus.ModelVenkrolSIV;
import com.example.scapeandrunparasites.client.renderer.LayerVenkrolTornado;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.client.renderer.entity.layer.LayerGlowing;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSIV;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderVenkrolSIV extends RenderMalleable<EntityVenkrolSIV, ModelVenkrolSIV> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/venkrolsiv.png");
   public static final ResourceLocation TEXTURE_FROZEN = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/test.png");

   public RenderVenkrolSIV(EntityRendererManager manager) {
      super(manager, new ModelVenkrolSIV(), 0.4F);
      this.addLayer(new LayerGlowing(this));
      this.addLayer(new LayerVenkrolTornado(this));
   }

   protected ResourceLocation getEntityTexture(EntityVenkrolSIV entity) {
      switch (entity.getSkin()) {
         case 120:
            return TEXTURE_FROZEN;
         default:
            return TEXTURES;
      }
   }

    @Override
    public ResourceLocation getTextureLocation(EntityVenkrolSIV entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityVenkrolSIV entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
