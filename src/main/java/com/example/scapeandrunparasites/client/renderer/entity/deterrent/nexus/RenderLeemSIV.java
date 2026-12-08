package com.example.scapeandrunparasites.client.renderer.entity.deterrent.nexus;

import com.example.scapeandrunparasites.client.model.entity.deterrent.nexus.ModelLeemSIV;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityLeemSIV;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderLeemSIV extends RenderMalleable<EntityLeemSIV, ModelLeemSIV> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/test.png");

    public RenderLeemSIV(EntityRendererManager manager) {
        super(manager, new ModelLeemSIV(), 0.4F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityLeemSIV entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityLeemSIV entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
