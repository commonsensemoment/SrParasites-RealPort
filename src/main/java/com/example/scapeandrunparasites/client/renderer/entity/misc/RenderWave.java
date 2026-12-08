package com.example.scapeandrunparasites.client.renderer.entity.misc;

import com.example.scapeandrunparasites.client.model.entity.misc.ModelNULL;
import com.example.scapeandrunparasites.entity.monster.EntityWave;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderWave extends MobRenderer<EntityWave, ModelNULL<EntityWave>> {
    public static final ResourceLocation TEXTURESS = new ResourceLocation("srparasites:textures/entity/monster/tendrilshyco.png");

    public RenderWave(EntityRendererManager manager) {
        super(manager, new ModelNULL<>(), 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityWave entity) {
        return TEXTURESS;
    }
}
