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
public class ParticleMultipleGore extends SpriteTexturedParticle {

   protected ParticleMultipleGore(World worldIn, double xCoordIn, double yCoordIn, double zCoordIn, double xSpeedIn, double ySpeedIn, double zSpeedIn, int texture) {
      super(worldIn, xCoordIn, yCoordIn, zCoordIn, (double)0.0F, (double)0.0F, (double)0.0F);
      if (texture == 0) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(ASSIMILATED1.toString()));
         if (Math.random() <= (double)0.5F) {
            this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(ASSIMILATED2.toString()));
         } else if (Math.random() <= (double)0.25F) {
            this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(ASSIMILATED3.toString()));
         }
      } else if (texture == 1) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(PURE1.toString()));
         if (Math.random() <= (double)0.5F) {
            this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(PURE2.toString()));
         } else if (Math.random() <= (double)0.25F) {
            this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(PURE3.toString()));
         }
      } else if (texture == 2) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(PRIMITIVE1.toString()));
         if (Math.random() <= (double)0.5F) {
            this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(PRIMITIVE2.toString()));
         } else if (Math.random() <= (double)0.25F) {
            this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(PRIMITIVE3.toString()));
         }
      } else if (texture == 3) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(ADAPTED1.toString()));
         if (Math.random() <= (double)0.5F) {
            this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(ADAPTED2.toString()));
         } else if (Math.random() <= (double)0.25F) {
            this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(ADAPTED3.toString()));
         }
      } else if (texture == 4) {
         this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(VOMIT1.toString()));
         if (Math.random() <= (double)0.5F) {
            this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(VOMIT2.toString()));
         } else if (Math.random() <= (double)0.5F) {
            this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(VOMIT3.toString()));
         } else if (Math.random() <= (double)0.5F) {
            this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(VOMIT4.toString()));
         } else if (Math.random() <= (double)0.5F) {
            this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(VOMIT5.toString()));
         } else if (Math.random() <= (double)0.5F) {
            this.setSprite(Minecraft.getInstance().func_147117_R().func_110572_b(VOMIT6.toString()));
         }
      }

      this.xd = xSpeedIn;
      this.yd = ySpeedIn;
      this.zd = zSpeedIn;
      this.setSize(0.01F, 0.01F);
      this.gravity = 0.04F;
      this.lifetime = 20 * (this.random.nextInt(3) + 1);
   }

   public void tick() {
      int age = this.age++;
      float maxAge = (float)this.lifetime;
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      this.yd -= (double)this.gravity;
      this.move(this.xd, this.yd, this.zd);
      this.xd *= (double)0.98F;
      this.yd *= (double)0.98F;
      this.zd *= (double)0.98F;
      if (maxAge - (float)age <= 5.0F & this.alpha >= 0.0F) {
         this.alpha -= 0.05F;
      }

      if (this.lifetime-- <= 0) {
         this.remove();
      }

      if (this.onGround) {
         this.xd *= (double)0.7F;
         this.zd *= (double)0.7F;
      }

   }

    @Override
    public IParticleRenderType getRenderType() {
        return IParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }
   public static final ResourceLocation ASSIMILATED1 = new ResourceLocation("srparasites", "particle/gore/flesh_assimilated1");
   public static final ResourceLocation ASSIMILATED2 = new ResourceLocation("srparasites", "particle/gore/flesh_assimilated2");
   public static final ResourceLocation ASSIMILATED3 = new ResourceLocation("srparasites", "particle/gore/flesh_assimilated3");
   public static final ResourceLocation PURE1 = new ResourceLocation("srparasites", "particle/gore/flesh_pure1");
   public static final ResourceLocation PURE2 = new ResourceLocation("srparasites", "particle/gore/flesh_pure2");
   public static final ResourceLocation PURE3 = new ResourceLocation("srparasites", "particle/gore/flesh_pure3");
   public static final ResourceLocation PRIMITIVE1 = new ResourceLocation("srparasites", "particle/gore/flesh_primitive1");
   public static final ResourceLocation PRIMITIVE2 = new ResourceLocation("srparasites", "particle/gore/flesh_primitive2");
   public static final ResourceLocation PRIMITIVE3 = new ResourceLocation("srparasites", "particle/gore/flesh_primitive3");
   public static final ResourceLocation ADAPTED1 = new ResourceLocation("srparasites", "particle/gore/flesh_adapted1");
   public static final ResourceLocation ADAPTED2 = new ResourceLocation("srparasites", "particle/gore/flesh_adapted2");
   public static final ResourceLocation ADAPTED3 = new ResourceLocation("srparasites", "particle/gore/flesh_adapted3");
   public static final ResourceLocation VOMIT1 = new ResourceLocation("srparasites", "particle/vomit/vomit1");
   public static final ResourceLocation VOMIT2 = new ResourceLocation("srparasites", "particle/vomit/vomit2");
   public static final ResourceLocation VOMIT3 = new ResourceLocation("srparasites", "particle/vomit/vomit3");
   public static final ResourceLocation VOMIT4 = new ResourceLocation("srparasites", "particle/vomit/vomit4");
   public static final ResourceLocation VOMIT5 = new ResourceLocation("srparasites", "particle/vomit/vomit5");
   public static final ResourceLocation VOMIT6 = new ResourceLocation("srparasites", "particle/vomit/vomit6");
}
