package com.example.scapeandrunparasites.client.renderer.entity.deterrent.nexus;

import com.example.scapeandrunparasites.client.model.entity.deterrent.nexus.ModelVenkrol;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.client.renderer.entity.layer.LayerGlowing;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrol;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderVenkrol extends RenderMalleable<EntityVenkrol, ModelVenkrol> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/venkrol.png");
   public static final ResourceLocation TEXTURE_FROZEN = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/test.png");

    public RenderVenkrol(EntityRendererManager manager) {
        super(manager, new ModelVenkrol(), 0.4F);
        this.addLayer(new LayerGlowing<>(this));
    }

   protected ResourceLocation getEntityTexture(EntityVenkrol entity) {
      switch (entity.getSkin()) {
         case 120:
            return TEXTURE_FROZEN;
         default:
            return TEXTURES;
      }
   }

    @Override
    public ResourceLocation getTextureLocation(EntityVenkrol entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityVenkrol entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
