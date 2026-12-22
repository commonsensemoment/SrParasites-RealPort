package com.example.scapeandrunparasites.client.renderer.entity.infected.head;

import com.example.scapeandrunparasites.client.model.entity.infected.head.ModelInfHorseHead;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfHorseHead;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderInfHorseHead extends RenderSRP<EntityInfHorseHead> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/horseh.png");

    public RenderInfHorseHead(EntityRendererManager manager) {
        super(manager, new ModelInfHorseHead(), 0.6F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityInfHorseHead entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityInfHorseHead entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
