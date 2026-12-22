package com.example.scapeandrunparasites.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ParticleDot extends Particle {
   public static final ResourceLocation DOT = new ResourceLocation("srparasites", "particle/dot");

   protected ParticleDot(World worldIn, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn, double ySpeedIn, double zSpeedIn, float r, float g, float b) {
      super(worldIn, xCoordIn, yCoordIn, zCoordIn);
      this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(DOT.toString()));
      this.quadSize = 2.0F;
      this.lifetime = 40;
      this.alpha = 0.0F;
      this.rCol = r / 255.0F;
      this.gCol = g / 255.0F;
      this.bCol = b / 255.0F;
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
      float maxAge = (float)this.lifetime;
      this.y = this.yo + (double)age * 0.01;
      if (age > 20) {
         this.alpha = (maxAge - (float)age) / maxAge;
      } else if (age <= 5 & age != 1) {
         this.alpha = ((float)age - maxAge) / maxAge;
      } else {
         this.alpha = 1.0F;
      }

      if (this.age++ >= this.lifetime) {
         this.remove();
      }

   }

   public int getRenderType() {
      return 1;
   }
}
