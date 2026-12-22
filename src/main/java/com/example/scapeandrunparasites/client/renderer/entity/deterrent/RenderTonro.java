package com.example.scapeandrunparasites.client.renderer.entity.deterrent;

import com.example.scapeandrunparasites.client.model.entity.deterrent.ModelTonro;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityTonro;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderTonro extends RenderMalleable<EntityTonro, ModelTonro> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/tonro.png");
   public static final ResourceLocation TEXTURE_FROZEN = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/kyphosisfrozen.png");

    public RenderTonro(EntityRendererManager manager) {
        super(manager, new ModelTonro(), 0.4F);
    }

   protected ResourceLocation getEntityTexture(EntityTonro entity) {
      switch (entity.getSkin()) {
         case 120:
            return TEXTURE_FROZEN;
         default:
            return TEXTURES;
      }
   }

    @Override
    public ResourceLocation getTextureLocation(EntityTonro entity) {
        switch (entity.getSkin()) {
            case 120:
                return STEXTURE;
            default:
                return TEXTURES;
        }
    }

    @Override
    protected void setupRotations(EntityTonro entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
