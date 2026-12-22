package com.example.scapeandrunparasites.client.renderer.entity.ancient;

import com.example.scapeandrunparasites.client.model.entity.ancient.ModelOroncoTen;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.ancient.EntityOroncoTen;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderOroncoTen extends RenderSRP<EntityOroncoTen> {
    public static final ResourceLocation TEXTURE00 = new ResourceLocation("srparasites:textures/entity/monster/oroncoten0.png");
    public static final ResourceLocation TEXTURE01 = new ResourceLocation("srparasites:textures/entity/monster/oroncoten1.png");

    public RenderOroncoTen(EntityRendererManager manager) {
        super(manager, new ModelOroncoTen(), 0.8F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityOroncoTen entity) {
        switch (entity.getSkin()) {
            case 1:
                return TEXTURE01;
            default:
                return TEXTURE00;
        }
    }
}
