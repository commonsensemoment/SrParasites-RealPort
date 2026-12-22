package com.example.scapeandrunparasites.client.renderer.entity.deterrent.nexus;

import com.example.scapeandrunparasites.client.model.entity.deterrent.nexus.ModelVenkrolSIII;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.client.renderer.entity.layer.LayerGlowing;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSIII;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderVenkrolSIII extends RenderMalleable<EntityVenkrolSIII, ModelVenkrolSIII> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/venkrolsiii.png");
   public static final ResourceLocation TEXTURE_FROZEN = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/test.png");

    public RenderVenkrolSIII(EntityRendererManager manager) {
        super(manager, new ModelVenkrolSIII(), 0.6F);
        this.addLayer(new LayerGlowing<>(this));
    }

   protected ResourceLocation getEntityTexture(EntityVenkrolSIII entity) {
      switch (entity.getSkin()) {
         case 120:
            return TEXTURE_FROZEN;
         default:
            return TEXTURES;
      }
   }

    @Override
    public ResourceLocation getTextureLocation(EntityVenkrolSIII entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityVenkrolSIII entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
