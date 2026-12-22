package com.example.scapeandrunparasites.client.renderer.entity.infected.head;

import com.example.scapeandrunparasites.client.model.entity.infected.head.ModelInfEndermanHead;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfEndermanHead;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderInfEndermanHead extends RenderSRP<EntityInfEndermanHead> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/endermanh.png");

    public RenderInfEndermanHead(EntityRendererManager manager) {
        super(manager, new ModelInfEndermanHead(), 0.6F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityInfEndermanHead entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityInfEndermanHead entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
