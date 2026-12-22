package com.example.scapeandrunparasites.client.renderer.entity.misc;

import com.example.scapeandrunparasites.client.model.ModelSRP;
import com.example.scapeandrunparasites.client.model.entity.misc.ModelBiomassPod;
import com.example.scapeandrunparasites.client.model.entity.misc.ModelBiomassVenkrol;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.EntityBiomass;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderBiomass extends RenderSRP<EntityBiomass> {
    protected static final ModelSRP<EntityBiomass> modelV = new ModelBiomassVenkrol();
    protected static final ModelSRP<EntityBiomass> modelP = new ModelBiomassPod();
    public static final ResourceLocation TEXTUREV = new ResourceLocation("srparasites:textures/entity/monster/biomassvenkrol.png");
    public static final ResourceLocation TEXTUREP = new ResourceLocation("srparasites:textures/entity/monster/biomasspod.png");

    public RenderBiomass(EntityRendererManager p_i47208_1_) {
        super(p_i47208_1_, modelV, 0.5F);
    }

    @Override
    protected void scale(EntityBiomass entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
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
    public ResourceLocation getTextureLocation(EntityBiomass entity) {
        switch (entity.getSkin()) {
            case 1:
                return TEXTUREV;
            case 2:
                return TEXTUREV;
            case 3:
                return TEXTUREV;
            case 4:
                return TEXTUREP;
            case 5:
                return TEXTUREP;
            case 6:
                return TEXTUREP;
            default:
                return TEXTUREP;
        }
    }

    @Override
    protected void setupRotations(EntityBiomass entityLiving, MatrixStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks) {
        super.setupRotations(entityLiving, matrixStackIn, ageInTicks, rotationYaw, partialTicks);
    }

    @Override
    public void render(EntityBiomass entity, float entityYaw, float partialTicks, MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn) {
        switch (entity.getSkin()) {
            case 1:
                this.model = modelV;
                break;
            case 2:
                this.model = modelV;
                break;
            case 3:
                this.model = modelV;
                break;
            case 4:
                this.model = modelP;
                break;
            case 5:
                this.model = modelP;
                break;
            case 6:
                this.model = modelP;
                break;
            default:
                return;
        }

        super.render(entity, entityYaw, partialTicks, matrixStackIn, bufferIn, packedLightIn);
    }
}
