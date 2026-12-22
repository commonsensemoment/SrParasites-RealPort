package com.example.scapeandrunparasites.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class ParticleCoolerFog extends Particle {
   private float speedHor;
   private float speedVer;
   private float ang;
   public static final ResourceLocation FOG_INTRO1 = new ResourceLocation("srparasites", "particle/fog/fog_intro1");
   public static final ResourceLocation FOG_INTRO2 = new ResourceLocation("srparasites", "particle/fog/fog_intro2");
   public static final ResourceLocation FOG_INTRO3 = new ResourceLocation("srparasites", "particle/fog/fog_intro3");
   public static final ResourceLocation FOG_INTRO4 = new ResourceLocation("srparasites", "particle/fog/fog_intro4");
   public static final ResourceLocation FOG_INTRO5 = new ResourceLocation("srparasites", "particle/fog/fog_intro5");
   public static final ResourceLocation FOG1 = new ResourceLocation("srparasites", "particle/fog/fog1");
   public static final ResourceLocation FOG2 = new ResourceLocation("srparasites", "particle/fog/fog2");
   public static final ResourceLocation FOG3 = new ResourceLocation("srparasites", "particle/fog/fog3");
   public static final ResourceLocation FOG4 = new ResourceLocation("srparasites", "particle/fog/fog4");

   protected ParticleCoolerFog(World worldIn, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn, double ySpeedIn, double zSpeedIn) {
      super(worldIn, xCoordIn, yCoordIn, zCoordIn);
      this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(FOG_INTRO1.toString()));
      this.quadSize = (float)((double)10.0F + Math.random() * (double)0.5F);
      this.lifetime = 144;
      this.alpha = 0.9F;
      float sXZ = 0.01F;
      this.speedHor = (float)(Math.random() * (double)sXZ - Math.random() * (double)sXZ);
      float sY = 0.005F;
      this.speedVer = (float)(Math.random() * (double)sY - Math.random() * (double)sY);
   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      int age = this.age++;
      this.y -= (double)this.speedVer;
      this.x += (double)this.speedHor;
      this.z += (double)this.speedHor;
      if (age >= 8) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(FOG_INTRO2.toString()));
      }

      if (age >= 16) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(FOG_INTRO3.toString()));
      }

      if (age >= 24) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(FOG_INTRO4.toString()));
      }

      if (age >= 32) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(FOG_INTRO5.toString()));
      }

      if (age >= 40) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(FOG1.toString()));
      }

      if (age >= 48) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(FOG2.toString()));
      }

      if (age >= 56) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(FOG3.toString()));
      }

      if (age >= 64) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(FOG4.toString()));
      }

      if (age >= 72) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(FOG1.toString()));
      }

      if (age >= 80) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(FOG2.toString()));
      }

      if (age >= 88) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(FOG3.toString()));
      }

      if (age >= 96) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(FOG4.toString()));
      }

      if (age >= 104) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(FOG_INTRO5.toString()));
      }

      if (age >= 112) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(FOG_INTRO4.toString()));
      }

      if (age >= 120) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(FOG_INTRO3.toString()));
      }

      if (age >= 128) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(FOG_INTRO2.toString()));
      }

      if (age >= 136) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(FOG_INTRO1.toString()));
      }

      if (this.age++ >= this.lifetime) {
         this.remove();
      }

   }

   public int getRenderType() {
      return 1;
   }
}
