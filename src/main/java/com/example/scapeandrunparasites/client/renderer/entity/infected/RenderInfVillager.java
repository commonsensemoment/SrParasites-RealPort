package com.example.scapeandrunparasites.client.renderer.entity.infected;

import com.example.scapeandrunparasites.client.model.entity.infected.ModelInfVillager;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfVillager;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderInfVillager extends RenderSRP<EntityInfVillager> {
    public static final ResourceLocation TEXTURE = new ResourceLocation("srparasites:textures/entity/monster/villager.png");
    public static final ResourceLocation TEXTURE1 = new ResourceLocation("srparasites:textures/entity/monster/villager1.png");

    public RenderInfVillager(EntityRendererManager manager) {
        super(manager, new ModelInfVillager(), 0.5F);
    }

    @Override
    protected void scale(EntityInfVillager entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
        float f = entitylivingbaseIn.getSelfeFlashIntensity(partialTickTime);
        float ff = entitylivingbaseIn.getSelfeFlashIntensity2();
        float f1 = 1.0F + MathHelper.sin(f * 100.0F) * f * 0.01F;
        f = MathHelper.clamp(f, 0.0F, 1.0F);
        f *= f;
        f *= f;
        float f2 = (1.0F + f * 0.4F) * f1;
        float f3 = (1.0F + f * 0.1F) / f1;
        matrixStackIn.scale(f2, ff * f3, f2);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityInfVillager entity) {
        switch (entity.getSkin()) {
            case 1:
                return TEXTURE1;
            default:
                return TEXTURE;
        }
    }

    @Override
    protected void setupRotations(EntityInfVillager entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }
}
