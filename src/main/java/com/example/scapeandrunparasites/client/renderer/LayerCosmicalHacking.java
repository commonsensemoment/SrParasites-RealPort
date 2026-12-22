package com.example.scapeandrunparasites.client.renderer;

import com.example.scapeandrunparasites.client.model.ModelSRP;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPCosmical;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LayerCosmicalHacking implements LayerRenderer<EntityPCosmical> {
   private static ResourceLocation LIGHTNING_TEXTURE = new ResourceLocation("srparasites:textures/entity/layer/cosmichasking.png");
   private RenderCosmical creeperRenderer;
   private ModelSRP modelIn;

   public LayerCosmicalHacking(RenderCosmical creeperRendererIn, ModelSRP model) {
      this.creeperRenderer = creeperRendererIn;
      this.modelIn = model;
   }

   public void doRenderLayer(EntityPCosmical entitylivingbaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
      if (entitylivingbaseIn.getShadowStatus() && !entitylivingbaseIn.getCloneC() && !entitylivingbaseIn.getTargetedEntityVictims().isEmpty()) {
         boolean flag = entitylivingbaseIn.isInvisible();
         RenderSystem.depthMask(!flag);
         this.creeperRenderer.entityTranslucent(LIGHTNING_TEXTURE);
         RenderSystem.func_179128_n(5890);
         RenderSystem.func_179096_D();
         float f = (float)entitylivingbaseIn.tickCount + partialTicks;
         RenderSystem.translatef(f * 0.01F, f * 0.01F, 0.0F);
         RenderSystem.func_179128_n(5888);
         RenderSystem.enableBlend();
         float f1 = 0.5F;
         RenderSystem.color4f(178.0F, 0.5F, 250.5F, 1.0F);
         RenderSystem.disableLighting();
         RenderSystem.blendFunc(SourceFactor.ONE, DestFactor.ONE);
         this.modelIn.func_178686_a(this.creeperRenderer.hasFoil());
         Minecraft.getInstance().gameRenderer.func_191514_d(true);
         this.modelIn.setupAnim(entitylivingbaseIn, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
         Minecraft.getInstance().gameRenderer.func_191514_d(false);
         RenderSystem.func_179128_n(5890);
         RenderSystem.func_179096_D();
         RenderSystem.func_179128_n(5888);
         RenderSystem.enableLighting();
         RenderSystem.disableBlend();
         RenderSystem.depthMask(flag);
      }

   }

   public boolean func_177142_b() {
      return false;
   }
}
