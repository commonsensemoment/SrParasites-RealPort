package com.example.scapeandrunparasites.client.renderer.entity.crude;

import com.example.scapeandrunparasites.client.model.entity.crude.ModelMes;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.client.renderer.entity.layer.LayerSnow;
import com.example.scapeandrunparasites.entity.monster.crude.EntityMes;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderMes extends RenderMalleable<EntityMes, ModelMes> {
    public static final ResourceLocation TEXTUREM = new ResourceLocation("srparasites:textures/entity/monster/mes.png");
    public static final ResourceLocation TEXTURE1 = new ResourceLocation("srparasites:textures/entity/monster/mes1.png");
    public static final ResourceLocation STEXTURE1 = new ResourceLocation("srparasites:textures/entity/monster/smes1.png");
    public static final ResourceLocation STEXTURE2 = new ResourceLocation("srparasites:textures/entity/monster/smes2.png");
    public static final ResourceLocation STEXTURE3 = new ResourceLocation("srparasites:textures/entity/monster/smes3.png");
    public static final ResourceLocation STEXTURE4 = new ResourceLocation("srparasites:textures/entity/monster/smes4.png");
    public static final ResourceLocation STEXTURE5 = new ResourceLocation("srparasites:textures/entity/monster/smes5.png");

    public RenderMes(EntityRendererManager manager) {
        super(manager, new ModelMes(), 0.7F);
        this.addLayer(new LayerSnow<>(this, new ResourceLocation("srparasites:textures/entity/layer/messnow.png"), (double)1.0F, (double)1.0F, (double)1.0F));
    }

    @Override
    protected void scale(EntityMes entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
        float f = entitylivingbaseIn.getSelfeFlashIntensity(partialTickTime);
        float f1 = 1.0F + MathHelper.sin(f * 100.0F) * f * 0.01F;
        f = MathHelper.clamp(f, 0.0F, 1.0F);
        f *= f;
        f *= f;
        float f2 = (1.0F + f * 0.4F) * f1;
        float f3 = (1.0F + f * 0.1F) / f1;
        matrixStackIn.scale(f2, f3, f2);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityMes entity) {
        switch (entity.getSkin()) {
            case 1:
                return TEXTURE1;
            case 121:
                return STEXTURE1;
            case 122:
                return STEXTURE2;
            case 123:
                return STEXTURE3;
            case 124:
                return STEXTURE4;
            case 125:
                return STEXTURE5;
            default:
                return TEXTUREM;
        }
    }

}
