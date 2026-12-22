package com.example.scapeandrunparasites.client.renderer.entity.infected;

import com.example.scapeandrunparasites.client.model.entity.infected.ModelInfDragonE;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfDragonE;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderInfDragonE extends RenderSRP<EntityInfDragonE> {
    public static final ResourceLocation TEXTURE = new ResourceLocation("srparasites:textures/entity/monster/infdragone.png");

    public RenderInfDragonE(EntityRendererManager manager) {
        super(manager, new ModelInfDragonE(), 1.2F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityInfDragonE entity) {
        return TEXTURE;
    }

    @Override
    protected void setupRotations(EntityInfDragonE entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
