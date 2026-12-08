package com.example.scapeandrunparasites.client.renderer.entity.derived;

import com.example.scapeandrunparasites.client.model.entity.derived.ModelHeblu;
import com.example.scapeandrunparasites.client.renderer.RenderCosmical;
import com.example.scapeandrunparasites.entity.monster.derived.EntityHeblu;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderHeblu extends RenderCosmical<EntityHeblu, ModelHeblu> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/heblu.png");
    public static final ResourceLocation TEXTURESEC = new ResourceLocation("srparasites:textures/entity/monster/heblumc.png");

    public RenderHeblu(EntityRendererManager manager) {
        super(manager, new ModelHeblu(), 1.3F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityHeblu entity) {
        return TEXTURES;
    }

    protected ResourceLocation getEntityTextureCosmical(EntityHeblu entity) {
        return TEXTURESEC;
    }
}
