package com.example.scapeandrunparasites.client.renderer.entity.ancient;

import com.example.scapeandrunparasites.client.model.entity.ancient.ModelOronco;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.ancient.EntityOronco;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderOronco extends RenderMalleable<EntityOronco, ModelOronco> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/oronco.png");

    public RenderOronco(EntityRendererManager manager) {
        super(manager, new ModelOronco(), 4.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityOronco entity) {
        return TEXTURES;
    }
}
