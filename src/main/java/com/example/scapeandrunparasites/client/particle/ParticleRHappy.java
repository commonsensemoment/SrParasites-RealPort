package com.example.scapeandrunparasites.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.IParticleRenderType;
import net.minecraft.client.particle.SpriteTexturedParticle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ParticleRHappy extends SpriteTexturedParticle {

   protected ParticleRHappy(World worldIn, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn, double ySpeedIn, double zSpeedIn) {
      super(worldIn, xCoordIn, yCoordIn, zCoordIn);
      this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(REDHAPPY.toString()));
      this.quadSize = 2.0F;
      this.lifetime = 40;
      if (ySpeedIn == (double)0.0F && (xSpeedIn != (double)0.0F || zSpeedIn != (double)0.0F)) {
         this.xd = xSpeedIn;
         this.yd = ySpeedIn + 0.1;
         this.zd = zSpeedIn;
      }

   }

    @Override
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }
   public static final ResourceLocation REDHAPPY = new ResourceLocation("srparasites", "particle/rhappy");
}
