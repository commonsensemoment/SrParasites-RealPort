package com.example.scapeandrunparasites.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class ParticleWind extends Particle {
   public static final ResourceLocation WIND1 = new ResourceLocation("srparasites", "particle/wind/wind1");
   public static final ResourceLocation WIND2 = new ResourceLocation("srparasites", "particle/wind/wind2");
   public static final ResourceLocation WIND3 = new ResourceLocation("srparasites", "particle/wind/wind3");
   public static final ResourceLocation WIND4 = new ResourceLocation("srparasites", "particle/wind/wind4");
   public static final ResourceLocation WIND5 = new ResourceLocation("srparasites", "particle/wind/wind5");
   public static final ResourceLocation WIND6 = new ResourceLocation("srparasites", "particle/wind/wind6");
   public static final ResourceLocation WIND7 = new ResourceLocation("srparasites", "particle/wind/wind7");
   public static final ResourceLocation WIND8 = new ResourceLocation("srparasites", "particle/wind/wind8");
   public static final ResourceLocation WIND9 = new ResourceLocation("srparasites", "particle/wind/wind9");
   public static final ResourceLocation WIND10 = new ResourceLocation("srparasites", "particle/wind/wind10");
   public static final ResourceLocation WIND11 = new ResourceLocation("srparasites", "particle/wind/wind11");
   public static final ResourceLocation WIND12 = new ResourceLocation("srparasites", "particle/wind/wind12");
   public static final ResourceLocation WIND13 = new ResourceLocation("srparasites", "particle/wind/wind13");

   protected ParticleWind(World worldIn, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn, double ySpeedIn, double zSpeedIn) {
      super(worldIn, xCoordIn, yCoordIn, zCoordIn);
      this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(WIND1.toString()));
      this.quadSize = 2.0F;
      this.lifetime = 52;
      this.field_190017_n = true;
      this.alpha = 0.5F;
      if (ySpeedIn != (double)0.0F || xSpeedIn != (double)0.0F || zSpeedIn != (double)0.0F) {
         this.xd = xSpeedIn;
         this.yd = ySpeedIn;
         this.zd = zSpeedIn;
      }

   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (this.age++ >= this.lifetime) {
         this.remove();
      }

      int age = this.age++;
      this.y += (double)age * this.yd;
      this.x += this.xd + (Math.random() * (double)age * 0.005 - Math.random() * (double)age * 0.005);
      this.z += this.zd + (Math.random() * (double)age * 0.005 - Math.random() * (double)age * 0.005);
      if (age >= 4) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(WIND2.toString()));
      }

      if (age >= 8) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(WIND3.toString()));
      }

      if (age >= 12) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(WIND4.toString()));
      }

      if (age >= 16) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(WIND5.toString()));
      }

      if (age >= 20) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(WIND6.toString()));
      }

      if (age >= 24) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(WIND7.toString()));
      }

      if (age >= 28) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(WIND8.toString()));
      }

      if (age >= 32) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(WIND9.toString()));
      }

      if (age >= 36) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(WIND10.toString()));
      }

      if (age >= 40) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(WIND11.toString()));
      }

      if (age >= 44) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(WIND12.toString()));
      }

      if (age >= 48) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(WIND13.toString()));
      }

   }

   public int getRenderType() {
      return 1;
   }
}
