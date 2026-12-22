package com.example.scapeandrunparasites.client.renderer;

import com.example.scapeandrunparasites.entity.tile.TileEntityRelayController;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.function.Function;
import net.minecraft.block.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class RenderRelayController extends TileEntitySpecialRenderer<TileEntityRelayController> {
   private static final String MAT_MAIN = "m_54acd2a9-1b93-8c80-6bd1-4d05c195c2a9";
   private static final String MTL_TEX_NAME = "pasted.png";
   private static final ResourceLocation TEX_OFF = new ResourceLocation("srparasites", "textures/blocks/arraytowertexture.png");
   private static final ResourceLocation TEX_ON = new ResourceLocation("srparasites", "textures/blocks/arraytowertextureon.png");
   private IBakedModel bakedOff;
   private IBakedModel bakedOn;

   public boolean isGlobalRenderer(TileEntityRelayController te) {
      return true;
   }

   private static String atlasSprite(String texNameNoExt) {
      return "srparasites:blocks/" + texNameNoExt;
   }

   private IBakedModel bakeForceAtlasSprite(String texNameNoExt) throws Exception {
      IModel raw = OBJLoader.INSTANCE.loadModel(new ResourceLocation("srparasites", "models/block/arraytowerlarge.obj"));
      if (raw instanceof OBJModel) {
         raw = ((OBJModel)raw).process(ImmutableMap.of("flip-v", "true"));
      }

      String full = atlasSprite(texNameNoExt);
      ImmutableMap.Builder<String, String> map = ImmutableMap.builder();
      map.put("m_54acd2a9-1b93-8c80-6bd1-4d05c195c2a9", full);
      map.put("pasted.png", full);
      map.put("pasted", full);
      map.put("OBJModel.Default.Texture.Name", full);
      map.put("OBJModel.White.Texture.Name", full);
      map.put("default", full);
      map.put("particle", full);
      map.put("texture", full);
      map.put("tex", full);
      IModel retextured = raw.retexture(map.build());
      TextureAtlasSprite forced = Minecraft.getInstance().func_147117_R().func_110572_b(full);
      Function<ResourceLocation, TextureAtlasSprite> sprites = (loc) -> forced;
      return retextured.bake(TRSRTransformation.identity(), DefaultVertexFormats.field_176600_a, sprites);
   }

   private void ensureBaked() {
      if (this.bakedOff == null || this.bakedOn == null) {
         try {
            this.bakedOff = this.bakeForceAtlasSprite("arraytowertexture");
            this.bakedOn = this.bakeForceAtlasSprite("arraytowertextureon");
         } catch (Exception e) {
            IBakedModel missing = Minecraft.getInstance().func_175602_ab().func_175023_a().func_178126_b().func_174951_a();
            this.bakedOff = missing;
            this.bakedOn = missing;
            e.printStackTrace();
         }

      }
   }

   public void render(TileEntityRelayController te, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
      if (te != null && te.func_145831_w() != null) {
         if (!isOptifineShadowPass()) {
            this.ensureBaked();
            boolean cooldownActive = false;

            try {
               cooldownActive = te.getCooldownRemainingTicks() > 0;
            } catch (Throwable var28) {
            }

            IBakedModel model = cooldownActive ? this.bakedOn : this.bakedOff;
            Minecraft mc = Minecraft.getInstance();
            BlockPos pos = te.getBlockPos();
            int blockL = te.func_145831_w().getBrightness(LightType.BLOCK, pos);
            int skyL = te.func_145831_w().getBrightness(LightType.SKY, pos);
            int level = Math.max(blockL, skyL);
            float brightness = 0.35F + (float)level / 15.0F * 0.65F;
            int r = (int)(brightness * 255.0F) & 255;
            int g = (int)(brightness * 255.0F) & 255;
            int b = (int)(brightness * 255.0F) & 255;
            RenderSystem.pushMatrix();
            RenderSystem.func_179137_b(x + (double)0.5F, y, z + (double)0.5F);
            RenderSystem.disableCull();
            RenderSystem.enableAlphaTest();
            RenderSystem.alphaFunc(516, 0.1F);
            RenderSystem.disableLighting();
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (isOptifineInstalled()) {
               ResourceLocation tex = cooldownActive ? TEX_ON : TEX_OFF;
               mc.getInstance().bind(tex);
               GL11.glTexParameteri(3553, 10241, 9728);
               GL11.glTexParameteri(3553, 10240, 9728);
               Tessellator tess = Tessellator.last();
               BufferBuilder buf = tess.getBuilder();
               buf.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);

               for(BakedQuad q : model.func_188616_a((BlockState)null, (Direction)null, 0L)) {
                  drawQuadAsStandalonePNG(buf, q, r, g, b, 255);
               }

               tess.end();
            } else {
               mc.getInstance().bind(TextureMap.field_110575_b);
               mc.func_175602_ab().func_175019_b().func_178262_a(model, brightness, 1.0F, 1.0F, 1.0F);
            }

            RenderSystem.enableCull();
            RenderSystem.disableAlphaTest();
            RenderSystem.popMatrix();
         }
      }
   }

   private static void drawQuadAsStandalonePNG(BufferBuilder buf, BakedQuad q, int r, int g, int b, int a) {
      int[] data = q.func_178209_a();
      int stride = data.length / 4;
      TextureAtlasSprite spr = q.func_187508_a();

      for(int v = 0; v < 4; ++v) {
         int i = v * stride;
         float x = Float.intBitsToFloat(data[i]);
         float y = Float.intBitsToFloat(data[i + 1]);
         float z = Float.intBitsToFloat(data[i + 2]);
         float uSprite = Float.intBitsToFloat(data[i + 4]);
         float vSprite = Float.intBitsToFloat(data[i + 5]);
         float u = uSprite;
         float vv = vSprite;
         if (spr != null) {
            float u0 = spr.func_94209_e();
            float v0 = spr.func_94206_g();
            float u1 = spr.func_94212_f();
            float v1 = spr.func_94210_h();
            float du = u1 - u0;
            float dv = v1 - v0;
            if (du != 0.0F) {
               u = (uSprite - u0) / du;
            }

            if (dv != 0.0F) {
               vv = (vSprite - v0) / dv;
            }
         }

         buf.vertex((double)x, (double)y, (double)z).uv((double)u, (double)vv).color(r, g, b, a).endVertex();
      }

   }

   private static boolean isOptifineInstalled() {
      try {
         Class.forName("net.optifine.Config");
         return true;
      } catch (Throwable var3) {
         try {
            Class.forName("optifine.OptiFineClassTransformer");
            return true;
         } catch (Throwable var2) {
            try {
               Class.forName("net.optifine.shaders.Shaders");
               return true;
            } catch (Throwable var1) {
               return false;
            }
         }
      }
   }

   private static boolean isOptifineShadowPass() {
      try {
         Class<?> shaders = Class.forName("net.optifine.shaders.Shaders");
         return shaders.getField("isShadowPass").getBoolean((Object)null);
      } catch (Throwable var1) {
         return false;
      }
   }
}
