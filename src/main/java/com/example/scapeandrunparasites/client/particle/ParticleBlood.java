package com.example.scapeandrunparasites.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class ParticleBlood extends Particle {
   public static final ResourceLocation BLOOD1 = new ResourceLocation("srparasites", "particle/blood1");
   public static final ResourceLocation BLOOD2 = new ResourceLocation("srparasites", "particle/blood2");
   public static final ResourceLocation BLOOD_LAND = new ResourceLocation("srparasites", "particle/blood_land");
   private final int type;
   private final float mroew = (float)((Math.random() - Math.random()) * 0.05);

   protected ParticleBlood(World worldIn, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn, double ySpeedIn, double zSpeedIn, int r) {
      super(worldIn, xCoordIn, yCoordIn, zCoordIn);
      this.type = r;
      this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(BLOOD1.toString()));
      this.quadSize = 2.0F;
      this.lifetime = 40;
      this.alpha = 0.9F;
      if (this.type == 1) {
         this.xd = (double)this.mroew;
         this.yd = ySpeedIn;
         this.zd = (double)this.mroew;
      }

   }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      int age = this.age++;
      this.move(this.xd, this.yd, this.zd);
      if (this.type == 0) {
         this.yd -= (double)0.5F;
      }

      if (this.type == 1) {
         this.func_187114_a(80);
         this.xo = this.x;
         this.yo = this.y;
         this.zo = this.z;
         this.yd = 0.31;
         this.xd += (double)this.mroew * (double)0.5F;
         this.zd += (double)this.mroew * (double)0.5F;
         this.gravity = 0.04F;
      }

      if (age >= 4) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(BLOOD2.toString()));
      }

      if (this.onGround) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(BLOOD_LAND.toString()));
         this.xd /= (double)10.0F;
         this.zd /= (double)10.0F;
      }

      if (this.age++ >= this.lifetime) {
         this.remove();
      }

   }

   public int getRenderType() {
      return 1;
   }
}
