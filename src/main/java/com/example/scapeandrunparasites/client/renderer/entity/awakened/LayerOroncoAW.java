package com.example.scapeandrunparasites.client.renderer.entity.awakened;

import com.example.scapeandrunparasites.client.model.ModelSRP;
import com.example.scapeandrunparasites.client.model.entity.awakened.ModelOroncoAW;
import com.example.scapeandrunparasites.entity.monster.awakened.EntityOroncoAW;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.util.ResourceLocation;

public class LayerOroncoAW extends LayerRenderer<EntityOroncoAW, ModelOroncoAW> {
    public static final ResourceLocation TEXTUREO = new ResourceLocation("srparasites:textures/entity/monster/test.png");
    private int part;
    private final RenderOroncoAW parent;
    private ModelSRP<EntityOroncoAW> model;

    public LayerOroncoAW(RenderOroncoAW in) {
        super(in);
        this.parent = in;
    }

    @Override
    public void render(MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn, EntityOroncoAW entitylivingbaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
    }
}
