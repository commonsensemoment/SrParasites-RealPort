package com.example.scapeandrunparasites.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class ParticleFlash extends Particle {
   public static final ResourceLocation FLASH = new ResourceLocation("srparasites", "particle/flash");
   private final int R;
   private final int G;
   private final int B;

   protected ParticleFlash(World worldIn, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn, double ySpeedIn, double zSpeedIn, int r, int g, int b) {
      super(worldIn, xCoordIn, yCoordIn, zCoordIn, (double)r, (double)g, (double)b);
      this.R = r;
      this.G = g;
      this.B = b;
      this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(FLASH.toString()));
      this.quadSize = 6.0F;
      this.lifetime = 8;
      if (ySpeedIn != (double)0.0F || xSpeedIn != (double)0.0F || zSpeedIn != (double)0.0F) {
         this.xd = xSpeedIn;
         this.yd = ySpeedIn;
         this.zd = zSpeedIn;
      }

   }

   public int getLightColor(float p_189214_1_) {
      int i = super.getLightColor(p_189214_1_);
      return 240 | i << 16;
   }

   public void tick() {
      int age = this.age++;
      float rot = 20.0F;
      if (age >= this.lifetime) {
         this.remove();
      } else {
         this.quadSize = 8.0F / ((float)age * 0.5F);
         this.alpha = (float)age / 0.1F;
         this.field_190014_F = (float)(Math.sin((double)(rot * (float)age)) * Math.cos((double)(rot * (float)age)));
         this.rCol = (float)(age * this.R);
         this.bCol = (float)(age * this.B);
         this.gCol = (float)(age * this.G);
      }
   }

   public int getRenderType() {
      return 1;
   }
}
