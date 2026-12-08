package com.example.scapeandrunparasites.client.renderer.entity.awakened;

import com.example.scapeandrunparasites.client.model.ModelSRP;
import com.example.scapeandrunparasites.client.model.entity.awakened.ModelOroncoAW;
import com.example.scapeandrunparasites.client.model.entity.awakened.ModelOroncoAWFL;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.awakened.EntityOroncoAW;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;

public class RenderOroncoAW extends RenderMalleable<EntityOroncoAW, ModelOroncoAW> {
    protected ModelSRP<EntityOroncoAW> mainModel2 = new ModelOroncoAWFL();
    protected ModelSRP<EntityOroncoAW> mainModel3 = new ModelOroncoAWFL();
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/test.png");

    public RenderOroncoAW(EntityRendererManager manager) {
        super(manager, new ModelOroncoAW(), 4.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityOroncoAW entity) {
        return TEXTURES;
    }
}
