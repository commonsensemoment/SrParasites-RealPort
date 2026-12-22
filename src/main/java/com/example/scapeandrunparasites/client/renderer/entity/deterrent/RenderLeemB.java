package com.example.scapeandrunparasites.client.renderer.entity.deterrent;

import com.example.scapeandrunparasites.client.model.entity.deterrent.ModelLeemB;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityLeemB;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderLeemB extends RenderSRP<EntityLeemB> {
   public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/leemb.png");

    public RenderLeemB(EntityRendererManager manager) {
        super(manager, new ModelLeemB(), 0.4F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityLeemB entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityLeemB entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
