package com.example.scapeandrunparasites.client.renderer.entity.inborn;

import com.example.scapeandrunparasites.client.model.entity.inborn.ModelMudo;
import com.example.scapeandrunparasites.entity.monster.inborn.EntityMudo;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderMudo extends MobRenderer<EntityMudo, ModelMudo> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/mudo.png");
    public static final ResourceLocation TEXTUREV = new ResourceLocation("srparasites:textures/entity/monster/mudov.png");
    public static final ResourceLocation TEXTUREB = new ResourceLocation("srparasites:textures/entity/monster/mudob.png");
    public static final ResourceLocation STEXTURE = new ResourceLocation("srparasites:textures/entity/monster/smudo.png");

    public RenderMudo(EntityRendererManager manager) {
        super(manager, new ModelMudo(), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityMudo entity) {
        switch (entity.getSkin()) {
            case 5: return TEXTUREV;
            case 6: return TEXTUREB;
            case 120: return STEXTURE;
            default: return TEXTURES;
        }
    }
}
