package com.example.scapeandrunparasites.client.renderer.entity.misc;

import com.example.scapeandrunparasites.entity.EntityBody;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderEntityBody extends EntityRenderer<EntityBody> {
    private static final ResourceLocation EVOKER_ILLAGER_FANGS = new ResourceLocation("textures/entity/illager/fangs.png");

    public RenderEntityBody(EntityRendererManager p_i47208_1_) {
        super(p_i47208_1_);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityBody entity) {
        return EVOKER_ILLAGER_FANGS;
    }
}
