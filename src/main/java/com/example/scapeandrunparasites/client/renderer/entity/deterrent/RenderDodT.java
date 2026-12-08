package com.example.scapeandrunparasites.client.renderer.entity.deterrent;

import com.example.scapeandrunparasites.client.model.entity.deterrent.ModelDodT;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityDodT;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderDodT extends RenderMalleable<EntityDodT, ModelDodT> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/dodt.png");

    public RenderDodT(EntityRendererManager manager) {
        super(manager, new ModelDodT(), 0.4F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityDodT entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityDodT entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
