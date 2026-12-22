package com.example.scapeandrunparasites.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteTexturedParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ParticleSpore extends SpriteTexturedParticle {

   public ParticleSpore(World worldIn, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn, double ySpeedIn, double zSpeedIn) {
      super(worldIn, xCoordIn + (double)0.0F, yCoordIn, zCoordIn + (double)0.0F, xSpeedIn, ySpeedIn, zSpeedIn);
      this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(WHITE1.toString()));
      if (Math.random() <= (double)0.5F) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(WHITE2.toString()));
      } else if (Math.random() <= (double)0.5F) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(WHITE3.toString()));
      } else if (Math.random() <= (double)0.5F) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(WHITE4.toString()));
      }

      this.xd = xSpeedIn * (double)0.2F + (Math.random() * (double)2.0F - (double)1.0F) * (double)0.02F;
      this.yd = ySpeedIn * (double)0.2F + (Math.random() * (double)2.0F - (double)1.0F) * (double)0.02F;
      this.zd = zSpeedIn * (double)0.2F + (Math.random() * (double)2.0F - (double)1.0F) * (double)0.02F;
      this.quadSize = 0.0F;
      this.lifetime = 200;
      this.gravity = 0.0F;
      float color = (float)((double)1.0F - Math.random() * (double)0.5F);
      this.alpha = 0.6F;
      this.rCol = color;
      this.gCol = color;
      this.bCol = color;
   }

    @Override
    public Particle setPower(float multiplier) {
        this.xd *= (double) multiplier;
        this.yd *= (double) multiplier;
        this.zd *= (double) multiplier;
        return this;
    }

   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if ((double)this.quadSize < 0.7 && this.age < 175) {
         this.quadSize += 0.05F;
      }

      if (this.age++ >= this.lifetime) {
         this.remove();
      }

      if (this.age >= 175) {
         this.quadSize -= 0.0278F;
         this.alpha -= 0.01F;
      }

      this.yd -= 0.04 * (double)this.gravity;
      this.move(this.xd, this.yd, this.zd);
      this.xd *= (double)0.98F;
      this.yd += 1.0E-16;
      this.zd *= (double)0.98F;
      if (this.onGround) {
         this.xd *= (double)0.7F;
         this.zd *= (double)0.7F;
         this.yd += 1.0E-5;
      }

   }

    @Override
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }
   public static final ResourceLocation WHITE1 = new ResourceLocation("srparasites", "particle/spore/spore_white1");
   public static final ResourceLocation WHITE2 = new ResourceLocation("srparasites", "particle/spore/spore_white2");
   public static final ResourceLocation WHITE3 = new ResourceLocation("srparasites", "particle/spore/spore_white3");
   public static final ResourceLocation WHITE4 = new ResourceLocation("srparasites", "particle/spore/spore_white4");
}
