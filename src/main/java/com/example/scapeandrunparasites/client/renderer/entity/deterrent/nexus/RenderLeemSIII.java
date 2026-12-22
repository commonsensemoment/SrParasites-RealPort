package com.example.scapeandrunparasites.client.renderer.entity.deterrent.nexus;

import com.example.scapeandrunparasites.client.model.entity.deterrent.nexus.ModelLeemSIII;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityLeemSIII;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderLeemSIII extends RenderMalleable<EntityLeemSIII, ModelLeemSIII> {
   public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/leemsiii.png");
   public static final ResourceLocation TEXTURE_FROZEN = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/test.png");

    public RenderLeemSIII(EntityRendererManager manager) {
        super(manager, new ModelLeemSIII(), 0.4F);
    }

   protected ResourceLocation getEntityTexture(EntityLeemSIII entity) {
      switch (entity.getSkin()) {
         case 120:
            return TEXTURE_FROZEN;
         default:
            return TEXTURES;
      }
   }

    @Override
    public ResourceLocation getTextureLocation(EntityLeemSIII entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityLeemSIII entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
