package com.example.scapeandrunparasites.client.renderer.entity.deterrent.nexus;

import com.example.scapeandrunparasites.client.model.entity.deterrent.nexus.ModelDodSIII;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityDodSIII;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderDodSIII extends RenderMalleable<EntityDodSIII, ModelDodSIII> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/dodsiii.png");
   public static final ResourceLocation TEXTURE_FROZEN = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/dispatcher3snowy.png");

    public RenderDodSIII(EntityRendererManager manager) {
        super(manager, new ModelDodSIII(), 0.4F);
    }

   protected ResourceLocation getEntityTexture(EntityDodSIII entity) {
      switch (entity.getSkin()) {
         case 120:
            return TEXTURE_FROZEN;
         default:
            return TEXTURES;
      }
   }

    @Override
    public ResourceLocation getTextureLocation(EntityDodSIII entity) {
        switch (entity.getSkin()) {
            case 120:
                return STEXTURE;
            default:
                return TEXTURES;
        }
    }

    @Override
    protected void setupRotations(EntityDodSIII entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
