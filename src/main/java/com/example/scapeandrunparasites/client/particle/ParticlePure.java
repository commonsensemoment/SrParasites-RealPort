package com.example.scapeandrunparasites.client.particle;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ParticlePure extends Particle {
   public static final int KIND_WAVE = 0;
   public static final int KIND_PULSE = 1;
   private final double cx;
   private final double cy;
   private final double cz;
   private final int kind;
   private double angle;
   private double radius;
   private double omega;
   private double up;
   private double out;
   private float startScale;

   public ParticlePure(World world, double x, double y, double z, int kind, TextureAtlasSprite sprite) {
      super(world, x, y, z, (double)0.0F, (double)0.0F, (double)0.0F);
      this.cx = x;
      this.cy = y;
      this.cz = z;
      this.kind = kind;
      this.lifetime = 22 + this.random.nextInt(14);
      this.field_190017_n = false;
      this.gravity = 0.0F;
      this.alpha = 0.95F;
      this.angle = this.random.nextDouble() * Math.PI * (double)2.0F;
      this.radius = 0.15 + this.random.nextDouble() * (double)0.25F;
      this.omega = 0.2 + this.random.nextDouble() * 0.2;
      this.up = 0.01 + this.random.nextDouble() * 0.02;
      this.out = 0.07 + this.random.nextDouble() * 0.05;
      this.startScale = 0.9F + this.random.nextFloat() * 0.5F;
      this.quadSize = 0.0F;
      this.setSprite(sprite);
      this.x += (this.random.nextDouble() - (double)0.5F) * 0.05;
      this.y += this.random.nextDouble() * 0.03;
      this.z += (this.random.nextDouble() - (double)0.5F) * 0.05;
   }

   public int getLightColor(float p_189214_1_) {
      float f = ((float)this.age + p_189214_1_) / (float)this.lifetime;
      f = MathHelper.clamp(f, 0.0F, 1.0F);
      int i = super.getLightColor(p_189214_1_);
      int j = i & 255;
      int k = i >> 16 & 255;
      j += (int)(f * 15.0F * 16.0F);
      if (j > 240) {
         j = 240;
      }

      return j | k << 16;
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      int age = this.age++;
      if (age >= this.lifetime) {
         this.remove();
      } else {
         float t = (float)age / (float)this.lifetime;
         float easeIn = (float)Math.min((double)1.0F, (double)t * (double)8.0F);
         float easeOut = (float)((double)1.0F - Math.max((double)0.0F, (double)(t - 0.5F) * (double)2.0F));
         this.quadSize = this.startScale * easeIn * easeOut;
         this.alpha = 0.95F * easeOut + 0.05F;
         if (age % 4 == 0 && this.random.nextBoolean()) {
            TextureAtlasSprite alt = SRPParticleRegistry.randPureSprite(this.random);
            if (alt != null) {
               this.setSprite(alt);
            }
         }

         if (this.kind == 0) {
            this.angle += this.omega;
            this.radius *= 0.992;
            double sx = Math.cos(this.angle) * this.radius;
            double sz = Math.sin(this.angle) * this.radius;
            double wob = Math.sin((double)age * 0.2 + this.angle) * 0.01;
            this.x = this.cx + sx + wob;
            this.z = this.cz + sz - wob;
            this.y += this.up;
         } else {
            double theta = this.angle;
            double r = (double)age * this.out;
            double curl = Math.sin((double)age * (double)0.25F) * 0.06;
            double sx = Math.cos(theta) * r - Math.sin(theta) * curl;
            double sz = Math.sin(theta) * r + Math.cos(theta) * curl;
            this.x = this.cx + sx;
            this.z = this.cz + sz;
            this.y = this.cy + Math.sin((double)age * (double)0.25F) * 0.03;
         }

      }
   }

   public int getRenderType() {
      return 1;
   }
}
