package com.example.scapeandrunparasites.client.renderer.entity.crude;

import com.example.scapeandrunparasites.client.model.entity.crude.ModelInhooM;
import com.example.scapeandrunparasites.entity.monster.crude.EntityInhooM;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderInhooM extends MobRenderer<EntityInhooM, ModelInhooM> {
    public static final ResourceLocation TEXTUREM = new ResourceLocation("srparasites:textures/entity/monster/inhoom.png");

    public RenderInhooM(EntityRendererManager manager) {
        super(manager, new ModelInhooM(), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityInhooM entity) {
        return TEXTUREM;
    }
}
