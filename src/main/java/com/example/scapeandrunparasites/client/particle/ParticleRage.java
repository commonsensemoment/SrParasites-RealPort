package com.example.scapeandrunparasites.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ParticleRage extends Particle {
   public static final ResourceLocation RAGE1 = new ResourceLocation("srparasites", "particle/rage1");
   public static final ResourceLocation RAGE2 = new ResourceLocation("srparasites", "particle/rage2");
   public static final ResourceLocation RAGE3 = new ResourceLocation("srparasites", "particle/rage3");

   protected ParticleRage(World worldIn, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn, double ySpeedIn, double zSpeedIn) {
      super(worldIn, xCoordIn, yCoordIn, zCoordIn);
      this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(RAGE1.toString()));
      if (Math.random() <= (double)0.5F) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(RAGE2.toString()));
      } else if (Math.random() <= (double)0.5F) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(RAGE3.toString()));
      }

      this.quadSize = 2.0F;
      this.lifetime = 30;
      if (ySpeedIn != (double)0.0F || xSpeedIn != (double)0.0F || zSpeedIn != (double)0.0F) {
         this.xd = xSpeedIn;
         this.yd = ySpeedIn;
         this.zd = zSpeedIn;
      }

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
      float mow = (float)(Math.random() - Math.random());
      float meow = (float)((Math.random() - Math.random()) * 0.1);
      float mreow = (float)(Math.random() * 0.2);
      this.alpha -= 0.05F;
      this.quadSize -= 0.08F;
      this.rCol = 1.0F - mreow;
      this.gCol = 1.0F - mreow;
      this.bCol = 1.0F - mreow;
      this.y -= (double)(0.01F + meow);
      this.x += (double)meow;
      this.z += (double)meow;
      this.field_190014_F = 0.01F * (float)age * mow;
      if (this.age++ >= this.lifetime) {
         this.remove();
      }

   }

   public int getRenderType() {
      return 1;
   }
}
