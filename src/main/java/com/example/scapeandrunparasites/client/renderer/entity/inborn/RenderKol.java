package com.example.scapeandrunparasites.client.renderer.entity.inborn;

import com.example.scapeandrunparasites.client.model.entity.inborn.ModelKol;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityKol;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderKol extends MobRenderer<EntityKol, ModelKol> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/mudo.png");

    public RenderKol(EntityRendererManager manager) {
        super(manager, new ModelKol(), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityKol entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityKol entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
