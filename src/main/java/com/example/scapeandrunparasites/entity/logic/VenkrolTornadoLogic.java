package com.example.scapeandrunparasites.entity.logic;

import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;

public class VenkrolTornadoLogic {
   public static void tickTornadoEffects(LivingEntity venkrol) {
      if (SRPConfigWorld.venkrolTornadoEnabled) {
         if (venkrol != null) {
            World world = venkrol.level;
            if (world != null && !world.isClientSide) {
               if (world.func_72896_J() && world.func_72911_I()) {
                  double x = venkrol.getX();
                  double y = venkrol.getY();
                  double z = venkrol.getZ();
                  double maxRadius = (double)120.0F;
                  double height = (double)50.0F;
                  AxisAlignedBB box = new AxisAlignedBB(x - maxRadius, y, z - maxRadius, x + maxRadius, y + height, z + maxRadius);
                  List<LivingEntity> targets = world.getEntitiesOfClass(LivingEntity.class, box);
                  if (!targets.isEmpty()) {
                     for(LivingEntity e : targets) {
                        if (e != venkrol && e.isAlive() && !isSRPParasite(e) && !(e.getY() < venkrol.getY())) {
                           applyTornadoForces(venkrol, e, maxRadius);
                        }
                     }

                  }
               }
            }
         }
      }
   }

   private static boolean isSRPParasite(LivingEntity e) {
      ResourceLocation rl = EntityList.getType(e);
      if (rl == null) {
         return false;
      } else {
         String modid = rl.getNamespace();
         return "srparasites".equals(modid);
      }
   }

   private static void applyTornadoForces(LivingEntity venkrol, LivingEntity target, double maxRadius) {
      if (target instanceof PlayerEntity) {
         PlayerEntity player = (PlayerEntity)target;
         ItemStack boots = (ItemStack)player.inventory.armor.get(0);
         if (!boots.isEmpty() && boots.getItem() == SRPItems.VENKROL_BOOTS.get()) {
            return;
         }

         if (player.isSpectator()) {
            return;
         }

         if (player.abilities.instabuild && player.abilities.flying) {
            return;
         }
      }

      World world = venkrol.level;
      if (world != null) {
         if (!target.isPassenger() && !target.removed) {
            double dx = venkrol.getX() - target.getX();
            double dz = venkrol.getZ() - target.getZ();
            double distSq = dx * dx + dz * dz;
            if (distSq < 1.0E-4) {
               distSq = 1.0E-4;
            }

            double horizDist = Math.sqrt(distSq);
            if (!(horizDist > maxRadius)) {
               double normX = dx / horizDist;
               double normZ = dz / horizDist;
               double pullTierFactor;
               if (horizDist >= (double)50.0F) {
                  pullTierFactor = 0.05;
               } else if (horizDist >= (double)25.0F) {
                  pullTierFactor = 0.1;
               } else if (horizDist >= (double)15.0F) {
                  pullTierFactor = 0.2;
               } else if (horizDist >= (double)10.0F) {
                  pullTierFactor = 0.35;
               } else if (horizDist >= (double)5.0F) {
                  pullTierFactor = 0.55;
               } else {
                  pullTierFactor = (double)1.0F;
               }

               double basePullStrength = 0.08;
               double baseSwirlStrength = 0.07;
               double pullStrength = basePullStrength * pullTierFactor;
               double swirlStrength = baseSwirlStrength * pullTierFactor;
               double swirlX = -normZ;
               double innerLiftRadius = (double)15.0F;
               double liftAccel = (double)0.0F;
               if (horizDist <= innerLiftRadius) {
                  double liftFactor = (double)1.0F - horizDist / innerLiftRadius;
                  if (liftFactor < (double)0.0F) {
                     liftFactor = (double)0.0F;
                  }

                  if (liftFactor > (double)1.0F) {
                     liftFactor = (double)1.0F;
                  }

                  double baseLiftAccel = (double)0.25F;
                  liftAccel = baseLiftAccel * liftFactor;
               }

               double heightAboveVenkrol = target.getY() - venkrol.getY();
               boolean inFlingZone = heightAboveVenkrol > (double)16.0F && horizDist < (double)12.0F;
               if (!(heightAboveVenkrol > (double)18.0F) || !(horizDist > (double)18.0F)) {
                  double radialDirX = normX;
                  double radialDirZ = normZ;
                  if (inFlingZone) {
                     radialDirX = -normX;
                     radialDirZ = -normZ;
                     double flingFactor = (double)1.0F - Math.min(horizDist / (double)12.0F, (double)1.0F);
                     double baseFlingMult = 1.4;
                     double maxFlingMult = (double)6.0F;
                     double flingMult = baseFlingMult + (maxFlingMult - baseFlingMult) * flingFactor;
                     pullStrength *= flingMult;
                     double baseSwirlMult = (double)1.0F;
                     double maxSwirlMult = 2.3;
                     double swirlMult = baseSwirlMult + (maxSwirlMult - baseSwirlMult) * flingFactor;
                     swirlStrength *= swirlMult;
                     double outwardBurst = 1.1 * flingFactor;
                     target.xd += radialDirX * outwardBurst;
                     target.zd += radialDirZ * outwardBurst;
                     double downwardBoost = -0.16 * flingFactor;
                     target.yd += downwardBoost;
                     if (target.yd < -1.6) {
                        target.yd = -1.6;
                     }
                  } else if (liftAccel > (double)0.0F && heightAboveVenkrol < (double)25.0F) {
                     target.yd += liftAccel;
                     if (target.yd > 1.2) {
                        target.yd = 1.2;
                     }

                     target.fallDistance = 0.0F;
                  }

                  double awayX = -normX;
                  double awayZ = -normZ;
                  double dotAway = target.xd * awayX + target.zd * awayZ;
                  double forceScale;
                  if (dotAway > (double)0.0F) {
                     forceScale = (double)1.0F;
                  } else {
                     forceScale = (double)0.25F;
                  }

                  pullStrength *= forceScale;
                  target.xd += radialDirX * pullStrength + swirlX * swirlStrength;
                  target.zd += radialDirZ * pullStrength + normX * swirlStrength;
                  target.hurtMarked = true;
               }
            }
         }
      }
   }
}
