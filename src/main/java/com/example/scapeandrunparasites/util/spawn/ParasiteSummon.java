package com.example.scapeandrunparasites.util.spawn;

import com.example.scapeandrunparasites.entity.ai.misc.EntityCanSummon;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPBeckon;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrol;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSII;
import com.example.scapeandrunparasites.entity.monster.deterrent.nexus.EntityVenkrolSIII;
import com.example.scapeandrunparasites.entity.projectile.EntityDropPod;
import com.example.scapeandrunparasites.entity.projectile.EntityMeteor;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.network.MsgQlipShake;
import com.example.scapeandrunparasites.network.SRPNetwork;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.EntityPredicates;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ParasiteSummon {
   public static void spawnM(EntityParasiteBase entityin, String[] out, int particle, boolean cannotDespawn, String name) {
      if (!entityin.level.isClientSide) {
         Random rand = new Random();
         double x = entityin.getX();
         double y = entityin.getY();
         double z = entityin.getZ();

         for(String s : out) {
            if (s != null) {
               String[] entityC = s.split(";");
               int max = Integer.parseInt(entityC[1]);
               int min = Integer.parseInt(entityC[2]);
               int count = 0;
               int total;
               if (min == max) {
                  total = min;
               } else {
                  total = rand.nextInt(max - min + 1) + min;
               }

               for(ResourceLocation entityR = new ResourceLocation(entityC[0]); count < total; ++count) {
                  MobEntity entityout = (MobEntity)EntityList.create(entityR, entityin.level);
                  if (entityout == null) {
                     return;
                  }

                  entityout.moveTo(x, y + (double)(entityin.height / 2.0F) + (double)0.5F, z, entityin.yRot, entityin.xRot);
                  entityout.finalizeSpawn(entityin.level.finalizeSpawn(new BlockPos(entityout)), (ILivingEntityData)null);
                  if (entityout instanceof EntityParasiteBase && cannotDespawn) {
                     EntityParasiteBase parasite = (EntityParasiteBase)entityout;
                     parasite.cannotDespawn(SRPConfig.convertedDespawn);
                     entityin.level.addFreshEntity(parasite);
                  } else {
                     entityin.level.addFreshEntity(entityout);
                  }
               }
            }
         }
      }

   }

   public static boolean SummonM(LivingEntity entityin, String[] out, int minRange, int maxRange, @Nullable LivingEntity target) {
      if (!entityin.level.isClientSide) {
         Random rand = new Random();
         double x = entityin.getX();
         double y = entityin.getY();
         double z = entityin.getZ();
         double var10000 = (double)(rand.nextInt(maxRange - minRange + 1) + minRange);
         var10000 = (double)(rand.nextInt(maxRange - minRange + 1) + minRange);
         int index = rand.nextInt(out.length);
         int limit = 0;
         boolean flag = true;

         while(true) {
            MobEntity entityout;
            while(true) {
               if (!flag) {
                  return false;
               }

               if (index >= out.length) {
                  index = 0;
                  ++limit;
               }

               if (limit == 2) {
                  return false;
               }

               if (out[index] != null) {
                  String[] entityC = out[index].split(";");
                  double chance = Double.parseDouble(entityC[1]);
                  if (rand.nextDouble() <= chance) {
                     double randomx = (double)(rand.nextInt(maxRange - minRange + 1) + minRange);
                     double randomz = (double)(rand.nextInt(maxRange - minRange + 1) + minRange);
                     if (rand.nextBoolean()) {
                        randomx *= (double)-1.0F;
                     }

                     if (rand.nextBoolean()) {
                        randomz *= (double)-1.0F;
                     }

                     if (entityin.level.getBlockState(new BlockPos(x + randomx, y, z + randomz)).getBlock() == Blocks.AIR && entityin.level.getBlockState(new BlockPos(x + randomx, y - (double)1.0F, z + randomz)).getBlock() != Blocks.AIR) {
                        entityout = (MobEntity)EntityList.create(new ResourceLocation(entityC[0]), entityin.level);
                        if (entityout == null) {
                           return false;
                        }

                        entityout.moveTo(x + randomx, y, z + randomz, entityin.yRot, entityin.xRot);
                        if (entityin.level.noCollision(entityout, entityout.getBoundingBox()).isEmpty()) {
                           if (entityin.level.getEntities(entityout, entityout.getBoundingBox().inflate((double)0.25F), EntityPredicates.field_94557_a).isEmpty()) {
                              entityout.finalizeSpawn(entityin.level.finalizeSpawn(new BlockPos(entityout)), (ILivingEntityData)null);
                              if (!(entityin instanceof EntityCanSummon)) {
                                 break;
                              }

                              EntityCanSummon father = (EntityCanSummon)entityin;
                              int points = Integer.parseInt(entityC[2]);
                              if (father.getTotalParasites() - father.getActualParasites() >= points) {
                                 father.setActualParasites(points);
                                 father.addID(entityout.getId(), points);
                                 break;
                              }

                              entityout.remove();
                              ++index;
                              continue;
                           }

                           entityout.remove();
                           ++index;
                           continue;
                        }

                        entityout.remove();
                        ++index;
                        continue;
                     }
                  }
               }

               ++index;
            }

            if (!(entityout instanceof EntityPStationaryArchitect)) {
               entityin.level.addFreshEntity(entityout);
               if (target != null) {
                  entityout.setTarget(target);
               }

               flag = false;
               return true;
            }

            if (!SRPConfigSystems.rsSky || entityout.level.canSeeSky(new BlockPos(entityout.getX(), entityout.getY() + (double)entityout.getStandingEyeHeight(), entityout.getZ()))) {
               switch (((EntityPStationaryArchitect)entityout).getParasiteIDRegister()) {
                  case 16:
                     EntityVenkrol vOut = (EntityVenkrol)entityout;
                     entityin.level.addFreshEntity(vOut);
                     if (target != null) {
                        vOut.setTarget(target);
                     }

                     entityin.level.broadcastEntityEvent(vOut, (byte)50);
                     break;
                  case 17:
                  default:
                     entityin.level.addFreshEntity(entityout);
                     if (target != null) {
                        entityout.setTarget(target);
                     }
                     break;
                  case 18:
                     EntityVenkrolSII vOutii = (EntityVenkrolSII)entityout;
                     entityin.level.addFreshEntity(vOutii);
                     if (target != null) {
                        vOutii.setTarget(target);
                     }

                     entityin.level.broadcastEntityEvent(vOutii, (byte)50);
                     break;
                  case 19:
                     EntityVenkrolSIII vOutiii = (EntityVenkrolSIII)entityout;
                     entityin.level.addFreshEntity(vOutiii);
                     if (target != null) {
                        vOutiii.setTarget(target);
                     }

                     entityin.level.broadcastEntityEvent(vOutiii, (byte)50);
               }

               return true;
            }

            entityout.remove();
            ++index;
         }
      } else {
         return false;
      }
   }

   public static boolean SummonM(EntityParasiteBase entityin, String[] out, int range, double tx, double ty, double tz, @Nullable LivingEntity target, boolean pod) {
      if (!entityin.level.isClientSide) {
         Random rand = new Random();
         double randomx = (double)rand.nextInt(range);
         double randomz = (double)rand.nextInt(range);
         if (rand.nextBoolean()) {
            randomx *= (double)-1.0F;
         }

         if (rand.nextBoolean()) {
            randomz *= (double)-1.0F;
         }

         int index = rand.nextInt(out.length);
         int limit = 0;
         boolean flag = true;

         MobEntity entityout;
         while(true) {
            if (!flag) {
               return false;
            }

            if (index >= out.length) {
               index = 0;
               ++limit;
            }

            if (limit == 2) {
               return false;
            }

            if (out[index] != null) {
               String[] entityC = out[index].split(";");
               double chance = Double.parseDouble(entityC[1]);
               if (rand.nextDouble() <= chance) {
                  if (entityin.level.getBlockState(new BlockPos(tx + randomx, ty, tz + randomz)).getBlock() == Blocks.AIR && entityin.level.getBlockState(new BlockPos(tx + randomx, ty - (double)1.0F, tz + randomz)).getBlock() != Blocks.AIR || pod) {
                     if (pod) {
                        EntityDropPod entityout2 = new EntityDropPod(entityin.level);
                        entityout2.moveTo(tx + randomx, ty, tz + randomz, entityin.yRot, entityin.xRot);
                        entityout2.setOwner(entityin.getParasiteType());
                        entityin.level.addFreshEntity(entityout2);
                        flag = false;
                        return true;
                     }

                     entityout = (MobEntity)EntityList.create(new ResourceLocation(entityC[0]), entityin.level);
                     if (entityout == null) {
                        return false;
                     }

                     entityout.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue((double)16.0F);
                     entityout.moveTo(tx + randomx, ty, tz + randomz, entityin.yRot, entityin.xRot);
                     entityout.finalizeSpawn(entityin.level.finalizeSpawn(new BlockPos(entityout)), (ILivingEntityData)null);
                     if (!(entityin instanceof EntityCanSummon)) {
                        break;
                     }

                     EntityCanSummon father = (EntityCanSummon)entityin;
                     int points = Integer.parseInt(entityC[2]);
                     if (father.getTotalParasites() - father.getActualParasites() >= points) {
                        father.setActualParasites(points);
                        father.addID(entityout.getId(), points);
                        break;
                     }

                     ++index;
                     continue;
                  }

                  randomx = (double)rand.nextInt(range);
                  randomz = (double)rand.nextInt(range);
                  if (rand.nextBoolean()) {
                     randomx *= (double)-1.0F;
                  }

                  if (rand.nextBoolean()) {
                     randomz *= (double)-1.0F;
                  }
               }
            }

            ++index;
         }

         if (entityin.getParasiteIDRegister() == 41) {
            if (entityout instanceof EntityPBeckon) {
               EntityPBeckon out2 = (EntityPBeckon)entityout;
               out2.setCanGrowTo(false);
               out2.setLifeB(300);
               out2.level.broadcastEntityEvent(out2, (byte)50);
            }
         } else if (entityout instanceof EntityVenkrol) {
            Block looking = entityin.level.getBlockState(entityout.blockPosition().below()).getBlock();
            if (looking == SRPBlocks.InfestedStain.get()) {
               return false;
            }

            entityout.level.broadcastEntityEvent(entityout, (byte)50);
         }

         entityin.level.addFreshEntity(entityout);
         if (target != null) {
            entityout.setTarget(target);
         }

         flag = false;
         if (entityout instanceof EntityParasiteBase) {
            EntityParasiteBase eOut = (EntityParasiteBase)entityout;
            eOut.setParasiteToFollow(entityin);
         }

         return true;
      } else {
         return false;
      }
   }

   public static void spawnMeteor(BlockPos pos, int rad, int minRad, World world) {
      if (SRPConfigWorld.meteorActive) {
         if (world != null && !world.isClientSide) {
            spawnMeteor(pos.getX(), pos.getY(), pos.getZ(), rad, minRad, world);
         }
      }
   }

   public static void spawnMeteor(int oX, int oY, int oZ, int rad, int minRad, World world) {
      if (rad > SRPConfigWorld.meteorRadius) {
         rad = SRPConfigWorld.meteorRadius;
      }

      if (minRad < SRPConfigWorld.meteorMinRadius) {
         minRad = SRPConfigWorld.meteorMinRadius;
      }

      if (rad < minRad) {
         rad = minRad + 1;
      }

      int origenX = world.random.nextInt(rad - minRad + 1) + minRad;
      if (world.random.nextBoolean()) {
         origenX *= -1;
      }

      int origenY = world.getHeight();
      int origenZ = world.random.nextInt(rad - minRad + 1) + minRad;
      if (world.random.nextBoolean()) {
         origenZ *= -1;
      }

      int targetX = world.random.nextInt(rad - minRad + 1) + minRad;
      if (world.random.nextBoolean()) {
         targetX *= -1;
      }

      int targetZ = world.random.nextInt(rad - minRad + 1) + minRad;
      if (world.random.nextBoolean()) {
         targetZ *= -1;
      }

      spawnMeteor(oX + origenX, origenY, oZ + origenZ, oX + targetX, oY, oZ + targetZ, world);
   }

   public static void spawnMeteor(int oX, int oY, int oZ, int tX, int tY, int tZ, World world) {
      double tarX = (double)tX;
      double tarY = (double)tY;
      double tarZ = (double)tZ;
      double dx = tarX - (double)oX;
      double dy = tarY - (double)oY;
      double dz = tarZ - (double)oZ;
      double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
      dx /= len;
      dy /= len;
      dz /= len;
      double speed = (double)10.5F;
      double motionX = dx * speed;
      double motionY = dy * speed;
      double motionZ = dz * speed;
      EntityMeteor meteor = new EntityMeteor(world, (double)oX, (double)oY, (double)oZ, motionX, motionY, motionZ);
      world.addFreshEntity(meteor);

      for(PlayerEntity mob : world.players) {
         SRPNetwork.CHANNEL.sendTo(new MsgQlipShake(0, 0, true, false, 0.0F), (ServerPlayerEntity)mob);
      }

   }
}
