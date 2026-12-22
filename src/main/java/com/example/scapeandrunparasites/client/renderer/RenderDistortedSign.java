package com.example.scapeandrunparasites.client.renderer;

import com.example.scapeandrunparasites.bestiary.client.gui.GuiDistortionHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;

public class RenderDistortedSign extends TileEntitySpecialRenderer<TileEntitySign> {
   private static final ResourceLocation SIGN_TEXTURE = new ResourceLocation("textures/entity/sign.png");
   private final ModelSign model = new ModelSign();

   public void render(TileEntitySign te, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
      Block block = te.getBlockState();
      RenderSystem.pushMatrix();
      if (block == Blocks.field_150472_an) {
         RenderSystem.translatef((float)x + 0.5F, (float)y + 0.5F, (float)z + 0.5F);
         float rot = (float)(te.func_145832_p() * 360) / 16.0F;
         RenderSystem.rotatef(-rot, 0.0F, 1.0F, 0.0F);
         this.model.field_78165_b.visible = true;
      } else {
         int meta = te.func_145832_p();
         float rot = 0.0F;
         if (meta == 2) {
            rot = 180.0F;
         }

         if (meta == 4) {
            rot = 90.0F;
         }

         if (meta == 5) {
            rot = -90.0F;
         }

         RenderSystem.translatef((float)x + 0.5F, (float)y + 0.5F, (float)z + 0.5F);
         RenderSystem.rotatef(-rot, 0.0F, 1.0F, 0.0F);
         RenderSystem.translatef(0.0F, -0.3125F, -0.4375F);
         this.model.field_78165_b.visible = false;
      }

      if (destroyStage >= 0) {
         this.func_147499_a(field_178460_a[destroyStage]);
         RenderSystem.func_179128_n(5890);
         RenderSystem.pushMatrix();
         RenderSystem.scalef(4.0F, 2.0F, 1.0F);
         RenderSystem.translatef(0.0625F, 0.0625F, 0.0625F);
         RenderSystem.func_179128_n(5888);
      } else {
         this.func_147499_a(SIGN_TEXTURE);
      }

      RenderSystem.func_179091_B();
      RenderSystem.pushMatrix();
      RenderSystem.scalef(0.6666667F, -0.6666667F, -0.6666667F);
      this.model.func_78164_a();
      RenderSystem.popMatrix();
      FontRenderer font = this.func_147498_b();
      RenderSystem.translatef(0.0F, 0.33333334F, 0.046666667F);
      RenderSystem.scalef(0.010416667F, -0.010416667F, 0.010416667F);
      RenderSystem.func_187432_a(0.0F, 0.0F, -0.010416667F);
      RenderSystem.depthMask(false);
      if (destroyStage < 0) {
         boolean distortSigns = GuiDistortionHelper.shouldDistortSigns(Minecraft.getInstance());

         for(int j = 0; j < te.field_145915_a.length; ++j) {
            if (te.field_145915_a[j] != null) {
               ITextComponent itextcomponent = te.field_145915_a[j];
               List<ITextComponent> list = GuiUtilRenderComponents.func_178908_a(itextcomponent, 90, font, false, true);
               String s = list != null && !list.isEmpty() ? ((ITextComponent)list.get(0)).func_150254_d() : "";
               if (j == te.field_145918_i) {
                  s = "> " + s + " <";
               }

               String shown = distortSigns ? GuiDistortionHelper.jamText(s) : s;
               font.draw(shown, -font.width(shown) / 2, j * 10 - te.field_145915_a.length * 5, 0);
            }
         }
      }

      RenderSystem.depthMask(true);
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.popMatrix();
      if (destroyStage >= 0) {
         RenderSystem.func_179128_n(5890);
         RenderSystem.popMatrix();
         RenderSystem.func_179128_n(5888);
      }

   }
}
