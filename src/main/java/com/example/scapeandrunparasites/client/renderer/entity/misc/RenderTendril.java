package com.example.scapeandrunparasites.client.renderer.entity.misc;

import com.example.scapeandrunparasites.client.model.ModelSRP;
import com.example.scapeandrunparasites.client.model.entity.misc.ModelTendrilAnged;
import com.example.scapeandrunparasites.client.model.entity.misc.ModelTendrilBano;
import com.example.scapeandrunparasites.client.model.entity.misc.ModelTendrilCanra;
import com.example.scapeandrunparasites.client.model.entity.misc.ModelTendrilDragonELW;
import com.example.scapeandrunparasites.client.model.entity.misc.ModelTendrilDragonERW;
import com.example.scapeandrunparasites.client.model.entity.misc.ModelTendrilEsor;
import com.example.scapeandrunparasites.client.model.entity.misc.ModelTendrilNogla;
import com.example.scapeandrunparasites.client.model.entity.misc.ModelTendrilShyco;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.EntityTendril;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.util.ResourceLocation;

public class RenderTendril extends RenderSRP<EntityTendril> {
    private static final ModelSRP<EntityTendril> shyco = new ModelTendrilShyco();
    private static final ModelSRP<EntityTendril> nogla = new ModelTendrilNogla();
    private static final ModelSRP<EntityTendril> bano = new ModelTendrilBano();
    private static final ModelSRP<EntityTendril> canra = new ModelTendrilCanra();
    private static final ModelSRP<EntityTendril> esor = new ModelTendrilEsor();
    private static final ModelSRP<EntityTendril> anged = new ModelTendrilAnged();
    private static final ModelSRP<EntityTendril> dragoneLW = new ModelTendrilDragonELW();
    private static final ModelSRP<EntityTendril> dragoneRW = new ModelTendrilDragonERW();
    public static final ResourceLocation TEXTURESS = new ResourceLocation("srparasites:textures/entity/monster/tendrilshyco.png");
    public static final ResourceLocation TEXTURESN = new ResourceLocation("srparasites:textures/entity/monster/tendrilnogla.png");
    public static final ResourceLocation TEXTURESB = new ResourceLocation("srparasites:textures/entity/monster/tendrilbano.png");
    public static final ResourceLocation TEXTURESC = new ResourceLocation("srparasites:textures/entity/monster/tendrilcanra.png");
    public static final ResourceLocation TEXTURESE = new ResourceLocation("srparasites:textures/entity/monster/tendrilesor.png");
    public static final ResourceLocation TEXTURESA = new ResourceLocation("srparasites:textures/entity/monster/tendrilanged.png");
    public static final ResourceLocation TEXTURESDLW = new ResourceLocation("srparasites:textures/entity/monster/tendrildragonelw.png");
    public static final ResourceLocation TEXTURESDRW = new ResourceLocation("srparasites:textures/entity/monster/tendrildragonerw.png");

    public RenderTendril(EntityRendererManager manager) {
        super(manager, shyco, 0.3F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityTendril entity) {
        switch (entity.getSkin()) {
            case 1:
                return TEXTURESS;
            case 2:
                return TEXTURESN;
            case 3:
                return TEXTURESC;
            case 4:
                return TEXTURESB;
            case 5:
                return TEXTURESE;
            case 6:
                return TEXTURESA;
            case 7:
                return TEXTURESDLW;
            case 8:
                return TEXTURESDRW;
            default:
                return TEXTURESS;
        }
    }

    @Override
    public void render(EntityTendril entity, float entityYaw, float partialTicks, MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn) {
        switch (entity.getSkin()) {
            case 1:
                this.model = shyco;
                break;
            case 2:
                this.model = nogla;
                break;
            case 3:
                this.model = canra;
                break;
            case 4:
                this.model = bano;
                break;
            case 5:
                this.model = esor;
                break;
            case 6:
                this.model = anged;
                break;
            case 7:
                this.model = dragoneLW;
                break;
            case 8:
                this.model = dragoneRW;
                break;
            default:
                return;
        }

        super.render(entity, entityYaw, partialTicks, matrixStackIn, bufferIn, packedLightIn);
    }
}
