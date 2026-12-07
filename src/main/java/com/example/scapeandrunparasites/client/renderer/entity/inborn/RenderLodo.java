package com.example.scapeandrunparasites.client.renderer.entity.inborn;

import com.example.scapeandrunparasites.client.model.entity.inborn.ModelLodo;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityLodo;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderLodo extends MobRenderer<EntityLodo, ModelLodo> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/lodo.png");
    public static final ResourceLocation STEXTURE = new ResourceLocation("srparasites:textures/entity/monster/slodo.png");

    public RenderLodo(EntityRendererManager manager) {
        super(manager, new ModelLodo(), 0.2F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityLodo entity) {
        return entity.getSkin() == 120 ? STEXTURE : TEXTURES;
    }
}
