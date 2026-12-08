package com.example.scapeandrunparasites.client.renderer.entity.crude;

import com.example.scapeandrunparasites.client.model.entity.crude.ModelHostII;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.crude.EntityHostII;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderHostII extends RenderMalleable<EntityHostII, ModelHostII> {
    public static final ResourceLocation TEXTUREM = new ResourceLocation("srparasites:textures/entity/monster/hostii.png");

    public RenderHostII(EntityRendererManager manager) {
        super(manager, new ModelHostII(), 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityHostII entity) {
        return TEXTUREM;
    }
}
