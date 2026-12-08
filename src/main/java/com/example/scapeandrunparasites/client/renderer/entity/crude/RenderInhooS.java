package com.example.scapeandrunparasites.client.renderer.entity.crude;

import com.example.scapeandrunparasites.client.model.entity.crude.ModelInhooS;
import com.example.scapeandrunparasites.entity.monster.crude.EntityInhooS;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderInhooS extends MobRenderer<EntityInhooS, ModelInhooS> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/inhoos.png");

    public RenderInhooS(EntityRendererManager manager) {
        super(manager, new ModelInhooS(), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityInhooS entity) {
        return TEXTURES;
    }
}
