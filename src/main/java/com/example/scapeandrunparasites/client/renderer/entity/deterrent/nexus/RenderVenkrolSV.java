package com.example.scapeandrunparasites.client.renderer.entity.deterrent.nexus;

import com.example.scapeandrunparasites.client.model.entity.deterrent.nexus.ModelVenkrolSV;
import com.example.scapeandrunparasites.client.model.entity.deterrent.nexus.ModelVenkrolSVMid;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSV;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderVenkrolSV extends RenderMalleable<EntityVenkrolSV, ModelVenkrolSV> {
   public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/venkrolsvmid.png");
   public static final ResourceLocation TEXTURE_FROZEN = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/svenkrolsvmid.png");

   public RenderVenkrolSV(EntityRendererManager manager) {
      super(manager, new ModelVenkrolSVMid(), 0.4F);
   }

   protected ResourceLocation getEntityTexture(EntityVenkrolSV entity) {
      switch (entity.getSkin()) {
         case 120:
            return TEXTURE_FROZEN;
         default:
            return TEXTURES;
      }
   }

    @Override
    public ResourceLocation getTextureLocation(EntityVenkrolSV entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityVenkrolSV entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
