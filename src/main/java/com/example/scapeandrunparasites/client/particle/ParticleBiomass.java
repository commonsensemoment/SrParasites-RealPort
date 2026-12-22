package com.example.scapeandrunparasites.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.SpriteTexturedParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ParticleBiomass extends SpriteTexturedParticle {

   protected ParticleBiomass(World worldIn, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn, double ySpeedIn, double zSpeedIn) {
      super(worldIn, xCoordIn, yCoordIn, zCoordIn);
      ParticleSpawner.spawnParticle(SRPEnumParticle.DOT, xCoordIn, yCoordIn, zCoordIn, (double)0.0F, (double)0.0F, (double)0.0F, 165, 255, 0);
      ParticleSpawner.spawnParticle(SRPEnumParticle.DOT, xCoordIn, yCoordIn, zCoordIn, (double)0.0F, (double)0.0F, (double)0.0F, 60, 229, 27);
      this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(BIOMASS1.toString()));
      if (Math.random() <= (double)0.5F) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(BIOMASS2.toString()));
      } else if (Math.random() <= (double)0.5F) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(BIOMASS3.toString()));
      } else if (Math.random() <= (double)0.5F) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(BIOMASS4.toString()));
      }

      this.quadSize = 3.0F;
      this.lifetime = 45;
      this.xd = xSpeedIn;
      this.yd = ySpeedIn;
      this.zd = zSpeedIn;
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
      if (this.age++ >= this.lifetime) {
         this.remove();
      }

      if (this.age >= 25) {
         this.quadSize -= 0.1F;
         this.rCol -= 0.03F;
         this.gCol -= 0.02F;
         this.bCol -= 0.025F;
      }

      this.yd += 0.005;
      this.move(this.xd, this.yd, this.zd);
      this.xd *= (double)0.98F;
      this.yd *= (double)0.98F;
      this.zd *= (double)0.98F;
      if (this.onGround) {
         this.xd *= (double)0.7F;
         this.zd *= (double)0.7F;
      }

   }

    @Override
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }
   public static final ResourceLocation BIOMASS1 = new ResourceLocation("srparasites", "particle/biomass1");
   public static final ResourceLocation BIOMASS2 = new ResourceLocation("srparasites", "particle/biomass2");
   public static final ResourceLocation BIOMASS3 = new ResourceLocation("srparasites", "particle/biomass3");
   public static final ResourceLocation BIOMASS4 = new ResourceLocation("srparasites", "particle/biomass4");
}
