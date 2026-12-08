package com.example.scapeandrunparasites.client.renderer.entity.deterrent.nexus;

import com.example.scapeandrunparasites.client.model.entity.deterrent.nexus.ModelLeemSII;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityLeemSII;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderLeemSII extends RenderMalleable<EntityLeemSII, ModelLeemSII> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/test.png");

    public RenderLeemSII(EntityRendererManager manager) {
        super(manager, new ModelLeemSII(), 0.4F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityLeemSII entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityLeemSII entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
