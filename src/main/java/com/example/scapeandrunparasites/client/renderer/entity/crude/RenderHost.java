package com.example.scapeandrunparasites.client.renderer.entity.crude;

import com.example.scapeandrunparasites.client.model.entity.crude.ModelHost;
import com.example.scapeandrunparasites.entity.monster.crude.EntityHost;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderHost extends MobRenderer<EntityHost, ModelHost> {
    public static final ResourceLocation TEXTUREM = new ResourceLocation("srparasites:textures/entity/monster/host.png");

    public RenderHost(EntityRendererManager manager) {
        super(manager, new ModelHost(), 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityHost entity) {
        return TEXTUREM;
    }
}
