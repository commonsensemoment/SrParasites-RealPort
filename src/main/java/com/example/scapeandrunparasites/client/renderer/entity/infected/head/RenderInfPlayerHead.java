package com.example.scapeandrunparasites.client.renderer.entity.infected.head;

import com.example.scapeandrunparasites.client.model.entity.infected.head.ModelInfPlayerHead;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfPlayerHead;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderInfPlayerHead extends RenderSRP<EntityInfPlayerHead> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/playerh.png");

    public RenderInfPlayerHead(EntityRendererManager manager) {
        super(manager, new ModelInfPlayerHead(), 0.6F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityInfPlayerHead entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityInfPlayerHead entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
