package com.example.scapeandrunparasites.client.renderer.entity.infected.head;

import com.example.scapeandrunparasites.client.model.entity.infected.head.ModelInfSheepHead;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfSheepHead;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderInfSheepHead extends RenderSRP<EntityInfSheepHead> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/sheeph.png");

    public RenderInfSheepHead(EntityRendererManager manager) {
        super(manager, new ModelInfSheepHead(), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityInfSheepHead entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityInfSheepHead entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
