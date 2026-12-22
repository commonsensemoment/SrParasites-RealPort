package com.example.scapeandrunparasites.client.particle;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class ParticleKirinWarning extends Particle {
   private static final ResourceLocation TEX = new ResourceLocation("srparasites", "textures/particle/kirin_warning.png");
   private final float sizeBlocks;
   private final float yaw;
   private final int max;

   public ParticleKirinWarning(World world, double x, double y, double z, float sizeBlocks, float yawRad, int maxAgeTicks) {
      super(world, x, y, z);
      this.sizeBlocks = sizeBlocks;
      this.yaw = yawRad;
      this.max = Math.max(1, maxAgeTicks);
      this.lifetime = this.max;
      this.field_190017_n = false;
      this.gravity = 0.0F;
      this.xd = this.yd = this.zd = (double)0.0F;
      this.alpha = 1.0F;
      this.func_70538_b(1.0F, 1.0F, 1.0F);
   }

   public int getRenderType() {
      return 3;
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      }

   }

   public void render(BufferBuilder buffer, Entity entityIn, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
      Minecraft.getInstance().getInstance().bind(TEX);
      RenderSystem.pushMatrix();
      RenderSystem.disableLighting();
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
      RenderSystem.disableCull();
      double x = this.x - field_70556_an;
      double y = this.y - field_70554_ao;
      double z = this.z - field_70555_ap;
      RenderSystem.func_179137_b(x, y, z);
      RenderSystem.rotatef((float)Math.toDegrees((double)this.yaw), 0.0F, 1.0F, 0.0F);
      float half = this.sizeBlocks * 0.5F;
      Tessellator tess = Tessellator.last();
      BufferBuilder buf = tess.getBuilder();
      buf.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
      buf.vertex((double)(-half), (double)0.0F, (double)(-half)).uv((double)0.0F, (double)0.0F).color(255, 255, 255, (int)(255.0F * this.alpha)).endVertex();
      buf.vertex((double)(-half), (double)0.0F, (double)half).uv((double)0.0F, (double)1.0F).color(255, 255, 255, (int)(255.0F * this.alpha)).endVertex();
      buf.vertex((double)half, (double)0.0F, (double)half).uv((double)1.0F, (double)1.0F).color(255, 255, 255, (int)(255.0F * this.alpha)).endVertex();
      buf.vertex((double)half, (double)0.0F, (double)(-half)).uv((double)1.0F, (double)0.0F).color(255, 255, 255, (int)(255.0F * this.alpha)).endVertex();
      tess.end();
      RenderSystem.enableCull();
      RenderSystem.disableBlend();
      RenderSystem.enableLighting();
      RenderSystem.popMatrix();
   }
}
