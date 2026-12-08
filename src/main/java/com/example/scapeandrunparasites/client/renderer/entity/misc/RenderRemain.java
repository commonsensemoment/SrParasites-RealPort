package com.example.scapeandrunparasites.client.renderer.entity.misc;

import com.example.scapeandrunparasites.entity.EntityRemain;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderRemain extends EntityRenderer<EntityRemain> {
    private static final ResourceLocation EVOKER_ILLAGER_FANGS = new ResourceLocation("textures/entity/illager/fangs.png");

    public RenderRemain(EntityRendererManager p_i47208_1_) {
        super(p_i47208_1_);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityRemain entity) {
        return EVOKER_ILLAGER_FANGS;
    }
}
