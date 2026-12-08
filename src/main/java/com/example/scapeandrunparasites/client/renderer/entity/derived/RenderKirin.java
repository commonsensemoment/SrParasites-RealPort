package com.example.scapeandrunparasites.client.renderer.entity.derived;

import com.example.scapeandrunparasites.client.model.entity.derived.ModelKirin;
import com.example.scapeandrunparasites.client.renderer.RenderCosmical;
import com.example.scapeandrunparasites.entity.monster.derived.EntityKirin;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderKirin extends RenderCosmical<EntityKirin, ModelKirin> {
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/test.png");
    public static final ResourceLocation TEXTURESEC = new ResourceLocation("srparasites:textures/entity/monster/testb.png");

    public RenderKirin(EntityRendererManager manager) {
        super(manager, new ModelKirin(), 1.3F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityKirin entity) {
        return TEXTURES;
    }

    protected ResourceLocation getEntityTextureCosmical(EntityKirin entity) {
        return TEXTURESEC;
    }
}
