package com.example.scapeandrunparasites.client.renderer.entity.infected.head;

import com.example.scapeandrunparasites.client.model.entity.infected.head.ModelInfHumanHead;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.infected.head.EntityInfHumanHead;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderInfHumanHead extends RenderSRP<EntityInfHumanHead> {
    public static final ResourceLocation TEXTURE = new ResourceLocation("srparasites:textures/entity/monster/humanh.png");
    public static final ResourceLocation TEXTURE1 = new ResourceLocation("srparasites:textures/entity/monster/humanh1.png");
    public static final ResourceLocation TEXTURE2 = new ResourceLocation("srparasites:textures/entity/monster/humanh2.png");
    public static final ResourceLocation TEXTURE3 = new ResourceLocation("srparasites:textures/entity/monster/humanhnocturn.png");

    public RenderInfHumanHead(EntityRendererManager manager) {
        super(manager, new ModelInfHumanHead(), 0.6F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityInfHumanHead entity) {
        switch (entity.getSkin()) {
            case 1:
                return TEXTURE1;
            case 2:
                return TEXTURE;
            case 10:
                return TEXTURE3;
            default:
                return TEXTURE;
        }
    }

    @Override
    protected void setupRotations(EntityInfHumanHead entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
