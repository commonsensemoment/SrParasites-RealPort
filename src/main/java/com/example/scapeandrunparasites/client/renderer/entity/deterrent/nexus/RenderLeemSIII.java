package com.example.scapeandrunparasites.client.renderer.entity.deterrent.nexus;

import com.example.scapeandrunparasites.client.model.entity.deterrent.nexus.ModelLeemSIII;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityLeemSIII;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderLeemSIII extends RenderMalleable<EntityLeemSIII, ModelLeemSIII> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/test.png");

    public RenderLeemSIII(EntityRendererManager manager) {
        super(manager, new ModelLeemSIII(), 0.4F);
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
