package com.example.scapeandrunparasites.client.renderer.entity.hijacked;

import com.example.scapeandrunparasites.client.model.entity.hijacked.ModelHiGolem;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.hijacked.EntityHiGolem;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderHiGolem extends RenderSRP<EntityHiGolem> {
    public static final ResourceLocation TEXTURE = new ResourceLocation("srparasites:textures/entity/monster/higolem.png");

    public RenderHiGolem(EntityRendererManager manager) {
        super(manager, new ModelHiGolem(), 0.6F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityHiGolem entity) {
        return TEXTURE;
    }

    @Override
    protected void setupRotations(EntityHiGolem entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
