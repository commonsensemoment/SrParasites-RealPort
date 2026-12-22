package com.example.scapeandrunparasites.client.renderer.entity.infected;

import com.example.scapeandrunparasites.client.model.entity.infected.ModelInfSquid;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfSquid;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderInfSquid extends RenderSRP<EntityInfSquid> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/squid.png");

    public RenderInfSquid(EntityRendererManager manager) {
        super(manager, new ModelInfSquid(), 0.5F);
    }

    @Override
    protected void scale(EntityInfSquid entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
    }

    @Override
    public ResourceLocation getTextureLocation(EntityInfSquid entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityInfSquid entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
