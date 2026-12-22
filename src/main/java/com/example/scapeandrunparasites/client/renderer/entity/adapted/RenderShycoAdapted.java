package com.example.scapeandrunparasites.client.renderer.entity.adapted;

import com.example.scapeandrunparasites.client.model.entity.adapted.ModelShycoAdapted;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityShycoAdapted;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderShycoAdapted extends RenderMalleable<EntityShycoAdapted, ModelShycoAdapted> {
    public static final ResourceLocation TEXTURE = new ResourceLocation("srparasites:textures/entity/monster/shycoa.png");
    public static final ResourceLocation TEXTURE2 = new ResourceLocation("srparasites:textures/entity/monster/shycoatyrant.png");
    public static final ResourceLocation TEXTURE3 = new ResourceLocation("srparasites:textures/entity/monster/shycoalovecraft.png");
    public static final ResourceLocation TEXTURE4 = new ResourceLocation("srparasites:textures/entity/monster/shycoaabyss.png");
    public static final ResourceLocation TEXTUREV = new ResourceLocation("srparasites:textures/entity/monster/shycoav.png");
    public static final ResourceLocation TEXTUREB = new ResourceLocation("srparasites:textures/entity/monster/shycoab.png");
    public static final ResourceLocation TEXTUREH = new ResourceLocation("srparasites:textures/entity/monster/shycoah.png");
   public static final ResourceLocation TEXTURE_FROZEN = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/test.png");

    public RenderShycoAdapted(EntityRendererManager manager) {
        super(manager, new ModelShycoAdapted(), 1.0F);
    }

   protected ResourceLocation getEntityTexture(EntityShycoAdapted entity) {
      switch (entity.getSkin()) {
         case 1:
            return TEXTURE2;
         case 5:
            return TEXTUREV;
         case 6:
            return TEXTUREB;
         case 7:
            return TEXTUREH;
         case 120:
            return TEXTURE_FROZEN;
         default:
            return TEXTURE;
      }
   }

    @Override
    protected void scale(EntityShycoAdapted entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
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
    public ResourceLocation getTextureLocation(EntityShycoAdapted entity) {
        switch (entity.getSkin()) {
            case 1:
                return TEXTURE2;
            case 5:
                return TEXTUREV;
            case 6:
                return TEXTUREB;
            case 7:
                return TEXTUREH;
            case 120:
                return STEXTURE;
            default:
                return TEXTURE;
        }
    }
}
