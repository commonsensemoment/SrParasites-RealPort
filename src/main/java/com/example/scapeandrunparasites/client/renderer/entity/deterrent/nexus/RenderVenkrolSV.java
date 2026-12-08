package com.example.scapeandrunparasites.client.renderer.entity.deterrent.nexus;

import com.example.scapeandrunparasites.client.model.entity.deterrent.nexus.ModelVenkrolSV;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSV;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderVenkrolSV extends RenderMalleable<EntityVenkrolSV, ModelVenkrolSV> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/venkrolsv.png");

    public RenderVenkrolSV(EntityRendererManager manager) {
        super(manager, new ModelVenkrolSV(), 0.4F);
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
