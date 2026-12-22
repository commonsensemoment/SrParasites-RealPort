package com.example.scapeandrunparasites.client.renderer.entity.deterrent.nexus;

import com.example.scapeandrunparasites.client.model.entity.deterrent.nexus.ModelDodSIV;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDodSIV;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderDodSIV extends RenderMalleable<EntityDodSIV, ModelDodSIV> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/dodsiv.png");
   public static final ResourceLocation TEXTURE_FROZEN = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/dispatcher4snowy.png");

    public RenderDodSIV(EntityRendererManager manager) {
        super(manager, new ModelDodSIV(), 0.4F);
    }

   protected ResourceLocation getEntityTexture(EntityDodSIV entity) {
      switch (entity.getSkin()) {
         case 120:
            return TEXTURE_FROZEN;
         default:
            return TEXTURES;
      }
   }

    @Override
    public ResourceLocation getTextureLocation(EntityDodSIV entity) {
        switch (entity.getSkin()) {
            case 120:
                return STEXTURE;
            default:
                return TEXTURES;
        }
    }

    @Override
    protected void setupRotations(EntityDodSIV entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
