package com.example.scapeandrunparasites.client.fx;

import net.minecraft.client.particle.Particle;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

public class ParticleInfestedLeaf extends Particle {
   private float yaw;
   private float pitch;
   private float rollVel;
   private float sway;
   private float swaySpeed;
   private float swayAmp;

   public ParticleInfestedLeaf(World w, double x, double y, double z) {
      super(w, x, y, z);
      int idx = w.random.nextInt(ClientSRPParticles.INFESTED_LEAF_SPRITES.length);
      this.setSprite(ClientSRPParticles.INFESTED_LEAF_SPRITES[idx]);
      this.quadSize = 5.6F + this.random.nextFloat() * 0.6F;
      this.lifetime = 80 + this.random.nextInt(80);
      this.gravity = 0.02F;
      this.xd = (this.random.nextDouble() - (double)0.5F) * 0.01;
      this.zd = (this.random.nextDouble() - (double)0.5F) * 0.01;
      this.yd = -0.01 - this.random.nextDouble() * 0.01;
      this.yaw = (float)(this.random.nextDouble() * Math.PI * (double)2.0F);
      this.pitch = (float)((this.random.nextDouble() * 0.7 - 0.35) * Math.PI * (double)0.25F);
      this.rollVel = (this.random.nextFloat() - 0.5F) * 0.12F;
      this.sway = this.random.nextFloat() * (float)Math.PI * 2.0F;
      this.swaySpeed = 0.15F + this.random.nextFloat() * 0.15F;
      this.swayAmp = 0.02F + this.random.nextFloat() * 0.02F;
      this.field_190017_n = true;
   }

   public void tick() {
      this.field_190015_G = this.field_190014_F;
      this.field_190014_F += this.rollVel;
      this.sway += this.swaySpeed;
      double flutterX = Math.cos((double)this.sway) * (double)this.swayAmp;
      double flutterZ = Math.sin((double)(this.sway * 1.3F)) * (double)this.swayAmp * 0.8;
      this.xd += flutterX * 0.2;
      this.zd += flutterZ * 0.2;
      this.yaw += (float)(Math.sin((double)this.sway * 0.7) * 0.003);
      this.pitch += (float)(Math.cos((double)this.sway * 0.9) * 0.003);
      this.yd -= 0.002 + 0.001 * Math.sin((double)this.sway * (double)0.5F);
      if (this.yd < -0.06) {
         this.yd = -0.06;
      }

      super.tick();
      if (!this.field_187133_m && !this.onGround) {
         this.xd *= 0.96;
         this.zd *= 0.96;
      } else {
         this.remove();
      }
   }

   public void render(BufferBuilder buffer, Entity entityIn, float partialTicks, float rotationX, float rotationZ, float rotationYZ, float rotationXY, float rotationXZ) {
      if (this.field_187119_C != null) {
         double x = this.xo + (this.x - this.xo) * (double)partialTicks - field_70556_an;
         double y = this.yo + (this.y - this.yo) * (double)partialTicks - field_70554_ao;
         double z = this.zo + (this.z - this.zo) * (double)partialTicks - field_70555_ap;
         float s = 0.1F * this.quadSize * 0.5F;
         float roll = this.field_190015_G + (this.field_190014_F - this.field_190015_G) * partialTicks;
         float cy = (float)Math.cos((double)this.yaw);
         float sy = (float)Math.sin((double)this.yaw);
         float cp = (float)Math.cos((double)this.pitch);
         float sp = (float)Math.sin((double)this.pitch);
         float cr = (float)Math.cos((double)roll);
         float sr = (float)Math.sin((double)roll);
         float rx = cr * cy + sr * sp * sy;
         float ry = sr * cp;
         float rz = -sr * sy + cr * sp * cy;
         float ux = -sr * cy + cr * sp * sy;
         float uy = cr * cp;
         float uz = sr * sy + cr * sp * cy;
         rx *= s;
         ry *= s;
         rz *= s;
         ux *= s;
         uy *= s;
         uz *= s;
         double x1 = x - (double)rx - (double)ux;
         double y1 = y - (double)ry - (double)uy;
         double z1 = z - (double)rz - (double)uz;
         double x2 = x - (double)rx + (double)ux;
         double y2 = y - (double)ry + (double)uy;
         double z2 = z - (double)rz + (double)uz;
         double x3 = x + (double)rx + (double)ux;
         double y3 = y + (double)ry + (double)uy;
         double z3 = z + (double)rz + (double)uz;
         double x4 = x + (double)rx - (double)ux;
         double y4 = y + (double)ry - (double)uy;
         double z4 = z + (double)rz - (double)uz;
         float u0 = this.field_187119_C.func_94209_e();
         float u1 = this.field_187119_C.func_94212_f();
         float v0 = this.field_187119_C.func_94206_g();
         float v1 = this.field_187119_C.func_94210_h();
         int light = this.getLightColor(partialTicks);
         int lightU = light >> 16 & '\uffff';
         int lightV = light & '\uffff';
         int a = (int)(this.alpha * 255.0F);
         int r = (int)(this.rCol * 255.0F);
         int g = (int)(this.gCol * 255.0F);
         int b = (int)(this.bCol * 255.0F);
         buffer.vertex(x1, y1, z1).uv((double)u1, (double)v1).color(r, g, b, a).func_187314_a(lightU, lightV).endVertex();
         buffer.vertex(x2, y2, z2).uv((double)u1, (double)v0).color(r, g, b, a).func_187314_a(lightU, lightV).endVertex();
         buffer.vertex(x3, y3, z3).uv((double)u0, (double)v0).color(r, g, b, a).func_187314_a(lightU, lightV).endVertex();
         buffer.vertex(x4, y4, z4).uv((double)u0, (double)v1).color(r, g, b, a).func_187314_a(lightU, lightV).endVertex();
      }
   }

   public int getRenderType() {
      return 1;
   }
}
