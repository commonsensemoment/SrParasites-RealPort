package com.example.scapeandrunparasites.client.renderer.entity.infected.head;

import com.example.scapeandrunparasites.client.model.entity.infected.head.ModelInfPigHead;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfPigHead;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderInfPigHead extends RenderSRP<EntityInfPigHead> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/pigh.png");

    public RenderInfPigHead(EntityRendererManager manager) {
        super(manager, new ModelInfPigHead(), 0.6F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityInfPigHead entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityInfPigHead entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
