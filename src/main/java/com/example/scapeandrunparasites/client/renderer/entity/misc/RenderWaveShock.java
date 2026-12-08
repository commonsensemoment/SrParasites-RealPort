package com.example.scapeandrunparasites.client.renderer.entity.misc;

import com.example.scapeandrunparasites.client.model.entity.misc.ModelNULL;
import com.example.scapeandrunparasites.entity.monster.EntityWaveShock;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderWaveShock extends MobRenderer<EntityWaveShock, ModelNULL<EntityWaveShock>> {
    public static final ResourceLocation TEXTURESS = new ResourceLocation("srparasites:textures/entity/monster/tendrilshyco.png");

    public RenderWaveShock(EntityRendererManager manager) {
        super(manager, new ModelNULL<>(), 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityWaveShock entity) {
        return TEXTURESS;
    }
}
