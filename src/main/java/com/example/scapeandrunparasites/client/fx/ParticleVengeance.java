package com.example.scapeandrunparasites.client.fx;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.math.vector.Vector3d;

public final class ParticleVengeance {
   private static final Random RAND = new Random();

   private ParticleVengeance() {
   }

   private static WorldClient world() {
      return Minecraft.getInstance().level;
   }

   public static void electricSparksAround(Vector3d center, float radius, int count) {
      WorldClient w = world();
      if (w != null) {
         for(int i = 0; i < count; ++i) {
            double ang = RAND.nextDouble() * Math.PI * (double)2.0F;
            double r = (double)radius * (0.2 + RAND.nextDouble() * 0.8);
            double px = center.x + Math.cos(ang) * r + (RAND.nextDouble() - (double)0.5F) * 0.2;
            double py = center.y + 0.2 + RAND.nextDouble() * 1.4;
            double pz = center.z + Math.sin(ang) * r + (RAND.nextDouble() - (double)0.5F) * 0.2;
            double vx = (RAND.nextDouble() - (double)0.5F) * 0.8;
            double vy = (RAND.nextDouble() - (double)0.5F) * 0.3;
            double vz = (RAND.nextDouble() - (double)0.5F) * 0.8;
            w.addParticle(ParticleTypes.SPELL_MOB, px, py, pz, 0.65, 0.1, 0.9, new int[0]);
            if (RAND.nextInt(3) == 0) {
               w.addParticle(ParticleTypes.CRIT_MAGIC, px, py, pz, vx, vy, vz, new int[0]);
            }

            if (RAND.nextInt(4) == 0) {
               w.addParticle(ParticleTypes.END_ROD, px, py, pz, vx * 0.2, vy * 0.2, vz * 0.2, new int[0]);
            }
         }

      }
   }

   public static void impactDust(Vector3d hitPos, int count) {
      WorldClient w = world();
      if (w != null) {
         int blockStateId = 1;
         int[] args = new int[]{blockStateId};

         for(int i = 0; i < count; ++i) {
            double px = hitPos.x + (RAND.nextDouble() - (double)0.5F) * 0.4;
            double py = hitPos.y + RAND.nextDouble() * 0.2;
            double pz = hitPos.z + (RAND.nextDouble() - (double)0.5F) * 0.4;
            double vx = (RAND.nextDouble() - (double)0.5F) * 0.35;
            double vy = 0.1 + RAND.nextDouble() * (double)0.25F;
            double vz = (RAND.nextDouble() - (double)0.5F) * 0.35;
            w.addParticle(ParticleTypes.BLOCK_DUST, px, py, pz, vx, vy, vz, args);
            if (RAND.nextBoolean()) {
               w.addParticle(ParticleTypes.DAMAGE_INDICATOR, px, py + 0.1, pz, (double)0.0F, 0.05, (double)0.0F, new int[0]);
            }
         }

      }
   }

   public static void heavyBleedAround(Vector3d center, int count) {
      WorldClient w = world();
      if (w != null) {
         for(int i = 0; i < count; ++i) {
            double px = center.x + (RAND.nextDouble() - (double)0.5F) * 0.8;
            double py = center.y + 0.3 + RAND.nextDouble() * 1.2;
            double pz = center.z + (RAND.nextDouble() - (double)0.5F) * 0.8;
            w.addParticle(ParticleTypes.SPELL_MOB, px, py, pz, 0.55, 0.02, 0.02, new int[0]);
            if (RAND.nextInt(4) == 0) {
               w.addParticle(ParticleTypes.DRIP_LAVA, px, py, pz, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);
            }
         }

      }
   }

   public static void lightningExplosion(Vector3d pos) {
      WorldClient w = world();
      if (w != null) {
         w.addParticle(ParticleTypes.EXPLOSION_HUGE, pos.x, pos.y + (double)0.5F, pos.z, (double)0.0F, (double)0.0F, (double)0.0F, new int[0]);

         for(int i = 0; i < 12; ++i) {
            double vx = (RAND.nextDouble() - (double)0.5F) * 0.6;
            double vy = RAND.nextDouble() * 0.4;
            double vz = (RAND.nextDouble() - (double)0.5F) * 0.6;
            w.addParticle(ParticleTypes.SMOKE_LARGE, pos.x, pos.y + 0.3, pos.z, vx, vy, vz, new int[0]);
         }

         for(int i = 0; i < 18; ++i) {
            double vx = (RAND.nextDouble() - (double)0.5F) * 1.1;
            double vy = RAND.nextDouble() * 0.7;
            double vz = (RAND.nextDouble() - (double)0.5F) * 1.1;
            w.addParticle(ParticleTypes.CRIT_MAGIC, pos.x, pos.y + 0.6, pos.z, vx, vy, vz, new int[0]);
         }

      }
   }
}
