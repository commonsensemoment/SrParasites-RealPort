package com.example.scapeandrunparasites.client.renderer.entity.deterrent;

import com.example.scapeandrunparasites.client.model.entity.deterrent.ModelRof;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityRof;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderRof extends RenderMalleable<EntityRof, ModelRof> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/rof.png");

    public RenderRof(EntityRendererManager manager) {
        super(manager, new ModelRof(), 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityRof entity) {
        return TEXTURES;
    }

    @Override
    protected void setupRotations(EntityRof entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
