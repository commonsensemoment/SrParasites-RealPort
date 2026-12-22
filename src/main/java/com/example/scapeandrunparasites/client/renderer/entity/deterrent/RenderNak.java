package com.example.scapeandrunparasites.client.renderer.entity.deterrent;

import com.example.scapeandrunparasites.client.model.entity.deterrent.ModelNak;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityNak;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderNak extends RenderMalleable<EntityNak, ModelNak> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/nak.png");
   public static final ResourceLocation TEXTURE_FROZEN = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/seizerfrozen.png");

    public RenderNak(EntityRendererManager manager) {
        super(manager, new ModelNak(), 0.4F);
    }

   protected ResourceLocation getEntityTexture(EntityNak entity) {
      switch (entity.getSkin()) {
         case 120:
            return TEXTURE_FROZEN;
         default:
            return TEXTURES;
      }
   }

    @Override
    public ResourceLocation getTextureLocation(EntityNak entity) {
        switch (entity.getSkin()) {
            case 120:
                return STEXTURE;
            default:
                return TEXTURES;
        }
    }

    @Override
    protected void setupRotations(EntityNak entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
