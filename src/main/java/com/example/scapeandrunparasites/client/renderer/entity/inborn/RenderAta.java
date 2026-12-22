package com.example.scapeandrunparasites.client.renderer.entity.inborn;

import com.example.scapeandrunparasites.client.model.entity.inborn.ModelAta;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityAta;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderAta extends RenderSRP<EntityAta> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/gnat.png");

    public RenderAta(EntityRendererManager manager) {
        super(manager, new ModelAta(), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityAta entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityAta entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
