package com.example.scapeandrunparasites.client.renderer.entity.infected.head;

import com.example.scapeandrunparasites.client.model.entity.infected.head.ModelInfVillagerHead;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfVillagerHead;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderInfVillagerHead extends RenderSRP<EntityInfVillagerHead> {
    public static final ResourceLocation TEXTURE = new ResourceLocation("srparasites:textures/entity/monster/villagerh.png");
    public static final ResourceLocation TEXTURE1 = new ResourceLocation("srparasites:textures/entity/monster/villagerh1.png");

    public RenderInfVillagerHead(EntityRendererManager manager) {
        super(manager, new ModelInfVillagerHead(), 0.6F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityInfVillagerHead entity) {
        switch (entity.getSkin()) {
            case 1:
                return TEXTURE1;
            default:
                return TEXTURE;
        }
    }

    @Override
    protected void setupRotations(EntityInfVillagerHead entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
