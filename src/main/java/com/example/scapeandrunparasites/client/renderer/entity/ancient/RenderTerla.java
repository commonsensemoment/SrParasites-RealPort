package com.example.scapeandrunparasites.client.renderer.entity.ancient;

import com.example.scapeandrunparasites.client.model.entity.ancient.ModelTerla;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.ancient.EntityTerla;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderTerla extends RenderMalleable<EntityTerla, ModelTerla> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/terla.png");

    public RenderTerla(EntityRendererManager manager) {
        super(manager, new ModelTerla(), 2.4F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityTerla entity) {
        return TEXTURES;
    }
}
