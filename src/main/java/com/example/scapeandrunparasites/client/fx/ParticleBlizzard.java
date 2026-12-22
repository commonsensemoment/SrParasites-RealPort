package com.example.scapeandrunparasites.client.fx;

import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ParticleBlizzard extends ParticleSnowShovel {
   private final EntityPlayerSP focus;

   public ParticleBlizzard(World w, double x, double y, double z, double vx, double vy, double vz, EntityPlayerSP focus) {
      super(w, x, y, z, vx, vy, vz);
      this.focus = focus;
      this.quadSize = 0.8F + this.random.nextFloat() * 0.6F;
      this.gravity = 0.06F;
      this.alpha = 0.95F;
      this.field_190017_n = true;
      this.lifetime = 200;
      this.xd = vx;
      this.yd = vy;
      this.zd = vz;
   }

   public void tick() {
      this.yd -= 0.02;
      super.tick();
      if (this.onGround) {
         this.remove();
      } else {
         if (this.focus != null && this.focus.distanceToSqr(this.x, this.y, this.z) > (double)400.0F) {
            this.remove();
         }

      }
   }
}
