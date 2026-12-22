package com.example.scapeandrunparasites.client.renderer.entity.infected.head;

import com.example.scapeandrunparasites.client.model.entity.infected.head.ModelInfDragonEHead;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfDragonEHead;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderInfDragonEHead extends RenderSRP<EntityInfDragonEHead> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/dragoneh.png");

    public RenderInfDragonEHead(EntityRendererManager manager) {
        super(manager, new ModelInfDragonEHead(), 0.6F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityInfDragonEHead entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityInfDragonEHead entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
