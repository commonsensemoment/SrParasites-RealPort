package com.example.scapeandrunparasites.client.renderer.entity.inborn;

import com.example.scapeandrunparasites.client.model.entity.inborn.ModelMor;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityMor;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderMor extends MobRenderer<EntityMor, ModelMor> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/test.png");

    public RenderMor(EntityRendererManager manager) {
        super(manager, new ModelMor(), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityMor entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityMor entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
