package com.example.scapeandrunparasites.util;

import net.minecraftforge.fml.network.PacketDistributor;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.block.BlockGore;
import com.example.scapeandrunparasites.entity.EntityParasiticScent;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanSummon;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPBeckon;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPFeral;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPInfected;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.EntityBiomass;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityBanoAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityCanraAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityEmanaAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityGimAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityHullAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityNoglaAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityRanracAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityShycoAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityWymoAdapted;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityZaaAdapted;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityNak;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityRof;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerBear;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerCow;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerEnderman;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerHorse;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerHuman;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerPig;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerSheep;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerVillager;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerWolf;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfBear;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfCow;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfEnderman;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfHorse;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfHuman;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfPig;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfSheep;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfVillager;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfWolf;
import com.example.scapeandrunparasites.entity.monster.infected.special.EntitySpeCow;
import com.example.scapeandrunparasites.entity.monster.infected.special.EntitySpeEnderman;
import com.example.scapeandrunparasites.entity.monster.infected.special.EntitySpeHuman;
import com.example.scapeandrunparasites.entity.monster.infected.special.EntitySpeVillager;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityBano;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityCanra;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityEmana;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityGim;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityHull;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityIki;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityNogla;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityRanrac;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityShyco;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityWymo;
import com.example.scapeandrunparasites.entity.monster.primitive.EntityZaa;
import com.example.scapeandrunparasites.entity.monster.pure.EntityAlafha;
import com.example.scapeandrunparasites.entity.monster.pure.EntityAnged;
import com.example.scapeandrunparasites.entity.monster.pure.EntityEsor;
import com.example.scapeandrunparasites.entity.monster.pure.EntityFlog;
import com.example.scapeandrunparasites.entity.monster.pure.EntityGanro;
import com.example.scapeandrunparasites.entity.monster.pure.EntityOmboo;
import com.example.scapeandrunparasites.entity.monster.pure.EntityOrch;
import com.example.scapeandrunparasites.entity.monster.pure.preeminent.EntityTenn;
import com.example.scapeandrunparasites.entity.projectile.EntityBomb;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.network.SRPPacketMovingSound;
import com.example.scapeandrunparasites.network.SRPPacketParticle;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.util.spawn.ParasiteSummon;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.SRPWorldData;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.effect.LightningBoltEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.Explosion;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.Level;

public class ParasiteEventEntity {
    public static boolean checkEntity(LivingEntity entity, String[] list, boolean inverted) {
        ResourceLocation enti = entity.getType().getRegistryName();
        return enti != null && checkName(enti.toString(), list, inverted);
    }

   public static boolean checkName(String potentialElement, String[] blacklist, boolean isWhitelist) {
      if (potentialElement == null) {
         return false;
      } else {
         Stream var10000 = Arrays.stream(blacklist);
         potentialElement.getClass();
         return var10000.anyMatch(potentialElement::contains) != isWhitelist;
      }
   }

    public static boolean canSpawnNext = true;

    public static boolean isParasite(Entity entity) {
        if (entity == null) return false;
        ResourceLocation id = entity.getType().getRegistryName();
        return id != null && SRPMain.MOD_ID.equals(id.getNamespace());
    }

    /**
     * Counts how many instances of a specific LivingEntity class exist within the chunk at the given BlockPos.
     */
    public static int entityChunkCount(World world, BlockPos pos, Class<? extends LivingEntity> mobC) {
        int minX = (pos.getX() >> 4) << 4;
        int minZ = (pos.getZ() >> 4) << 4;
        AxisAlignedBB box = new AxisAlignedBB(minX, 0, minZ, minX + 16, world.getMaxBuildHeight(), minZ + 16);
        return world.getEntitiesOfClass(mobC, box).size();
    }

    /**
     * Spawns entities around a source LivingEntity based on a semicolon-delimited config array ("modid:entity;chance;count").
     */
    public static void spawnM(LivingEntity entityin, String[] out, int range, boolean cannotDespawn, String name) {
        if (entityin.level.isClientSide || !(entityin.level instanceof ServerWorld)) return;
        ServerWorld serverWorld = (ServerWorld) entityin.level;
        Random rand = new Random();
        double x = entityin.getX();
        double y = entityin.getY();
        double z = entityin.getZ();

        for (String entry : out) {
            if (entry == null) continue;
            String[] entityC = entry.split(";");
            if (entityC.length < 3) continue;

            try {
                double chance = Double.parseDouble(entityC[1]);
                int total = Integer.parseInt(entityC[2]);
                if (chance < rand.nextDouble()) continue;

                ResourceLocation entityR = new ResourceLocation(entityC[0]);
                EntityType<?> type = ForgeRegistries.ENTITIES.getValue(entityR);
                if (type == null) return;

                for (int count = 0; total > count; ++count) {
                    double randomX = (range > 0) ? (rand.nextInt(range) * (rand.nextBoolean() ? 1.0D : -1.0D)) : 0.0D;
                    double randomZ = (range > 0) ? (rand.nextInt(range) * (rand.nextBoolean() ? 1.0D : -1.0D)) : 0.0D;
                    BlockPos spawnPos = new BlockPos(x + randomX, y + (double) (entityin.getBbHeight() / 2.0F) + 0.5D, z + randomZ);
                    Entity spawned = type.spawn(serverWorld, null, null, spawnPos, SpawnReason.MOB_SUMMONED, false, false);
                    if (spawned instanceof MobEntity) {
                        if (cannotDespawn && SRPConfig.convertedDespawn) {
                            ((MobEntity) spawned).setPersistenceRequired();
                        }
                    }
                }
            } catch (NumberFormatException ignored) {
                // Skip malformed config entries safely
            }
        }
    }

    public static boolean SummonM(LivingEntity entityin, String[] out, int range, @Nullable LivingEntity target) {
        if (entityin.level.isClientSide || !(entityin.level instanceof ServerWorld)) return false;
        ServerWorld serverWorld = (ServerWorld) entityin.level;
        Random rand = new Random();
        double x = entityin.getX();
        double y = entityin.getY();
        double z = entityin.getZ();

        int index = rand.nextInt(out.length);
        int limit = 0;

        while (true) {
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
                if (chance >= rand.nextDouble()) {
                    double randomx = (double) rand.nextInt(range) * (rand.nextBoolean() ? 1.0D : -1.0D);
                    double randomz = (double) rand.nextInt(range) * (rand.nextBoolean() ? 1.0D : -1.0D);
                    BlockPos checkPos = new BlockPos(x + randomx, y, z + randomz);

                    if (serverWorld.getBlockState(checkPos).isAir() && !serverWorld.getBlockState(checkPos.below()).isAir()) {
                        EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(entityC[0]));
                        if (type == null) return false;

                        Entity spawned = type.spawn(serverWorld, null, null, checkPos, SpawnReason.MOB_SUMMONED, false, false);
                        if (spawned instanceof MobEntity) {
                            MobEntity mobOut = (MobEntity) spawned;
                            if (target != null) {
                                mobOut.setTarget(target);
                            }
                            return true;
                        }
                    }
                }
            }
            ++index;
        }
    }

    public static boolean SummonM(LivingEntity entityin, String[] mobList, int range, double x, double y, double z, @Nullable LivingEntity target, boolean flag) {
        if (entityin.level.isClientSide || mobList == null || mobList.length == 0) {
            return false;
        }
        String chosen = mobList[entityin.level.random.nextInt(mobList.length)];
        String[] parts = chosen.split(";");
        ResourceLocation id = new ResourceLocation(parts[0]);
        EntityType<?> type = ForgeRegistries.ENTITIES.getValue(id);
        if (type == null) {
            return false;
        }
        Entity spawned = type.create(entityin.level);
        if (spawned == null) {
            return false;
        }
        double offsetX = x + (entityin.level.random.nextDouble() - 0.5D) * (double) range;
        double offsetZ = z + (entityin.level.random.nextDouble() - 0.5D) * (double) range;
        spawned.moveTo(offsetX, y, offsetZ, entityin.level.random.nextFloat() * 360.0F, 0.0F);
        if (spawned instanceof MobEntity) {
            ((MobEntity) spawned).finalizeSpawn((IServerWorld) entityin.level, entityin.level.getCurrentDifficultyAt(spawned.blockPosition()), SpawnReason.MOB_SUMMONED, null, null);
            if (target != null && target.isAlive()) {
                ((MobEntity) spawned).setTarget(target);
            }
        }
        return entityin.level.addFreshEntity(spawned);
    }

   public static void spawnNext(EntityParasiteBase entityin, EntityParasiteBase entityout, boolean effects, boolean thunder) {
      if (!entityin.removed) {
         if (entityout != null) {
            boolean flag = entityin.isOnFire();
            entityin.remove();
            entityout.moveTo(entityin.getX(), entityin.getY(), entityin.getZ(), entityin.yRot, entityin.xRot);
            entityout.finalizeSpawn(entityin.level.finalizeSpawn(new BlockPos(entityout)), (ILivingEntityData)null);
            entityout.cannotDespawn(entityin.isPersistenceRequired());
            if (entityin.hasCustomName()) {
               entityout.setCustomName(entityin.getCustomName());
               entityout.setCustomNameVisible(entityin.isCustomNameVisible());
            }

            entityin.level.addFreshEntity(entityout);
            if (entityin instanceof EntityPMalleable && entityout instanceof EntityPMalleable) {
               ((EntityPMalleable)entityout).copyResistancesFrom((EntityPMalleable)entityin);
            }

            if (effects) {
               entityout.particleStatus((byte)7);
            }

            if (thunder && SRPConfig.thunderEnable) {
               entityout.level.addFreshEntity(new LightningBoltEntity(entityout.level, entityout.getX(), entityout.getY(), entityout.getZ(), true));
            }

            if (flag) {
               entityout.setHealth(entityout.getMaxHealth() * 0.5F);
               entityout.setSecondsOnFire(8);
            }

         }
      }
   }

   public static boolean spawnBiomassFromBeckon(EntityParasiteBase entityin, int stage, LivingEntity target, boolean payfather, String[] ground, String[] air) {
      if (!entityin.level.isClientSide) {
         String[] mobListG = ground;
         if (entityin.getY() + (double)3.0F <= target.getY()) {
            if (stage == 1) {
               return false;
            }

            mobListG = air;
         }

         Random rand = new Random();
         int index = rand.nextInt(mobListG.length);
         int limit = 0;

         for(boolean flag = true; flag; ++index) {
            if (index >= mobListG.length) {
               index = 0;
               ++limit;
            }

            if (limit == 2) {
               return false;
            }

            if (mobListG[index] != null) {
               String[] entityC = mobListG[index].split(";");
               if (entityC.length != 3) {
                  SRPMain.logger.error("Malformed string: " + mobListG[index].toString() + " in the beckon spawn pool configuration, safely exiting loop. Did you forget a semicolon?");
                  return false;
               }

               double chance = Double.parseDouble(entityC[1]);
               EntityCanSummon father = (EntityCanSummon)entityin;
               int points = Integer.parseInt(entityC[2]);
               if (father.getTotalParasites() - father.getActualParasites() < points && payfather) {
                  ++index;
               }

               double b = (double)0.0F;
               if (stage == 3) {
                  b = (double)0.5F;
               }

               if (getWorldBeckonSpawnLimit(entityin)) {
                  EntityBiomass entityout = new EntityBiomass(entityin.level, entityin, (float)stage, target, payfather);
                  entityout.moveTo(entityin.getX(), entityin.getY() + (double)entityin.getStandingEyeHeight() + b, entityin.getZ(), entityin.yRot, entityin.xRot);
                  double d0 = (double)((float)entityin.getX() + entityin.level.random.nextFloat());
                  double d1 = (double)((float)entityin.getY() + entityin.getStandingEyeHeight() + entityin.level.random.nextFloat());
                  double d2 = (double)((float)entityin.getZ() + entityin.level.random.nextFloat());
                  double d3 = d0 - entityin.getX();
                  double d4 = d1 - entityin.getY();
                  double d5 = d2 - entityin.getZ();
                  double d6 = (double)MathHelper.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
                  d3 /= d6;
                  d4 /= d6;
                  double var60 = d5 / d6;
                  double d7 = (double)0.5F / (d6 / (double)4.0F + 0.1);
                  d7 *= (double)(entityin.level.random.nextFloat() * entityin.level.random.nextFloat() + 1.7F);
                  double k = (double)3.0F;
                  if (stage == 3) {
                     k = (double)5.0F;
                  }

                  d3 *= d7 * k;
                  d4 *= d7 * (double)2.0F;
                  d5 = d7 * k;
                  entityout.setMotion(d3, d4, d5, 0.4, (double)0.5F);
                  entityout.setFuse(80);
                  entityout.setParasite(entityC[0], points);
                  entityout.setSkin(stage);
                  if (entityin.isOnFire()) {
                     entityout.setSecondsOnFire(8);
                  }

                  entityin.level.addFreshEntity(entityout);
                  if (payfather) {
                     father.setActualParasites(points);
                     father.addID(entityout.getId(), points);
                  }

                  flag = false;
                  return true;
               }

               EntityBomb entityAlt = new EntityBomb(entityin.level, entityin, false);
               if (entityin.getLevel().random.nextInt() < 40) {
                  return false;
               }

               if (entityin.getTarget() != null) {
                  entityAlt.moveTo(entityin.getX(), entityin.getY() + (double)entityin.getStandingEyeHeight() + b, entityin.getZ(), entityin.yRot, entityin.xRot);
                  double d0 = (double)((float)entityin.getX() + entityin.level.random.nextFloat());
                  double d1 = (double)((float)entityin.getY() + entityin.getStandingEyeHeight() + entityin.level.random.nextFloat());
                  double d2 = (double)((float)entityin.getZ() + entityin.level.random.nextFloat());
                  double d3 = d0 - entityin.getX();
                  double d4 = d1 - entityin.getY();
                  double d5 = d2 - entityin.getZ();
                  double d6 = (double)MathHelper.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
                  d3 /= d6;
                  d4 /= d6;
                  double var10000 = d5 / d6;
                  double d7 = (double)0.5F / (d6 / (double)4.0F + 0.1);
                  d7 *= (double)(entityin.level.random.nextFloat() * entityin.level.random.nextFloat() + 1.7F);
                  double k = (double)3.0F;
                  if (stage == 3) {
                     k = (double)5.0F;
                  }

                  d3 *= d7 * k;
                  d4 *= d7 * (double)2.0F;
                  d5 = d7 * k;
                  entityAlt.setMotion(d3, d4, d5, 0.4, (double)0.5F);
                  entityAlt.setFuse(60);
                  entityAlt.setStren(0.0F);
                  entityAlt.setSkin(1);
                  entityAlt.setDamage((float)entityin.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue(), 2);
                  entityAlt.xRot -= -20.0F;
                  entityin.level.addFreshEntity(entityAlt);
                  entityAlt.updateSTR();
                  SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(entityin.getX(), entityin.getY(), entityin.getZ(), 0.5F, 0.5F, (byte)10));
               }
            }
         }
      }

      return false;
   }

    public static void spawnFromList(Entity entityin, String[] out, @Nullable LivingEntity target) {
        if (!(entityin.level instanceof ServerWorld)) return;
        ServerWorld serverWorld = (ServerWorld) entityin.level;
        String chosen = out[entityin.level.random.nextInt(out.length)];
        EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(chosen));
        if (type != null) {
            Entity spawned = type.spawn(serverWorld, null, null, entityin.blockPosition(), SpawnReason.MOB_SUMMONED, false, false);
            if (spawned instanceof MobEntity && target != null) {
                ((MobEntity) spawned).setTarget(target);
            }
        }
    }

   public static void convertEntity(LivingEntity entityin, CompoundNBT tags, boolean ignoreKey, String[] list) {
      if (entityin != null) {
         World world = entityin.level;
         if (!world.isClientSide) {
            if (SRPSaveData.get(entityin.level).getEvolutionPhase(entityin.field_71093_bK) < SRPConfigSystems.evolutionFeralNoSim || !convertEntityFeral(entityin, tags, true, list)) {
               if (tags.contains("srpcothimmunity")) {
                  int key = tags.getInt("srpcothimmunity");
                  if (key == 0 && !ignoreKey) {
                     entityin.removeEffect(SRPPotions.COTH_E.get());
                     return;
                  }

                  entityin.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 100, 3, false, false));
                  SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(entityin.getX(), entityin.getY(), entityin.getZ(), entityin.orbHeight, entityin.height, (byte)1));
                  ++key;
                  tags.putInt("srpcothimmunity", key);
                  if (key < 3 && !ignoreKey) {
                     return;
                  }

                  SRPSaveData dataLol = SRPSaveData.get(entityin.level);
                  int goo = SRPConfigSystems.disloCOTHTiers ? dataLol.getCurrentCode(SRPSaveData.getDimId(entityin.level), 1) : 0;
                  if (goo != 0) {
                     EntityParasiteBase halo = getRandomFeral(entityin.level);
                     if (goo >= SRPConfigSystems.disloCOTHTiersValue1) {
                        halo = getRandomPrimitive(entityin.level);
                     }

                     if (goo >= SRPConfigSystems.disloCOTHTiersValue2) {
                        halo = getRandomAdapted(entityin.level);
                     }

                     if (goo >= SRPConfigSystems.disloCOTHTiersValue3) {
                        halo = getRandomPure(entityin.level);
                     }

                     halo.copyPosition(entityin);
                     world.func_72900_e(entityin);
                     halo.finalizeSpawn(world.finalizeSpawn(new BlockPos(halo)), (ILivingEntityData)null);
                     if (entityin.hasCustomName()) {
                        halo.setCustomName(entityin.getCustomName());
                        halo.setCustomNameVisible(entityin.isCustomNameVisible());
                     }

                     world.addFreshEntity(halo);
                     world.levelEvent((PlayerEntity)null, 1026, new BlockPos(halo), 0);
                     halo.particleStatus((byte)7);
                     halo.cannotDespawn(SRPConfig.convertedDespawn);
                     if (key >= 10) {
                        halo.addEffect(new EffectInstance(SRPPotions.EPEL_E.get(), 600, 0, false, false));
                     }

                     return;
                  }

                  String mobname;
                  try {
                     mobname = EntityList.getType(entityin).toString();
                  } catch (Exception e) {
                     SRPMain.logger.log(Level.ERROR, "Problem while converting entity", e);
                     spawnInsider(entityin, world, tags);
                     return;
                  }

                  boolean flag = true;

                  for(String s : list) {
                     String[] here = s.split(";");

                     try {
                        if (here[0] == null || here[1] == null) {
                           spawnInsider(entityin, world, tags);
                           return;
                        }
                     } catch (Exception e) {
                        SRPMain.logger.log(Level.ERROR, "Problem while converting entity", e);
                        spawnInsider(entityin, world, tags);
                        return;
                     }

                     if (here[0].equals(mobname)) {
                        Entity outOne = EntityList.create(new ResourceLocation(here[1]), world);
                        if (outOne == null) {
                           spawnInsider(entityin, world, tags);
                           return;
                        }

                        if (outOne instanceof EntityPInfected) {
                           EntityPInfected entityout = (EntityPInfected)outOne;
                           SRPSaveData.get(world).addNumberIDDataSpawn(entityout.getParasiteIDRegister());
                           entityout.copyPosition(entityin);
                           world.func_72900_e(entityin);
                           entityout.setHost(mobname);
                           entityout.finalizeSpawn(world.finalizeSpawn(new BlockPos(entityout)), (ILivingEntityData)null);
                           if (entityin.hasCustomName()) {
                              entityout.setCustomName(entityin.getCustomName());
                              entityout.setCustomNameVisible(entityin.isCustomNameVisible());
                           }

                           world.addFreshEntity(entityout);
                           world.levelEvent((PlayerEntity)null, 1026, new BlockPos(entityout), 0);
                           if (SRPConfigSystems.generationUse) {
                              entityout.setHealth(entityout.getHealth() * getSimCOTHMod(dataLol, world));
                           }

                           entityout.particleStatus((byte)7);
                           entityout.cannotDespawn(SRPConfig.convertedDespawn);
                           if (key >= 10) {
                              entityout.addEffect(new EffectInstance(SRPPotions.EPEL_E.get(), 600, 0, false, false));
                           }

                           AxisAlignedBB axisalignedbb = (new AxisAlignedBB(entityout.blockPosition())).inflate((double)14.0F);

                           for(LivingEntity mob : entityout.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
                              if (mob.hasEffect(SRPPotions.COTH_E.get())) {
                                 tags = mob.getEntityData();
                                 if (tags.contains("srpcothimmunity")) {
                                    key = tags.getInt("srpcothimmunity");
                                    if (key == 1 && mob.getEffect(SRPPotions.COTH_E.get()).getAmplifier() > 1) {
                                       ++key;
                                       tags.putInt("srpcothimmunity", key);
                                    }
                                 }
                              }
                           }
                        } else if (outOne instanceof MobEntity) {
                           MobEntity entityout = (MobEntity)outOne;
                           entityout.copyPosition(entityin);
                           world.func_72900_e(entityin);
                           entityout.finalizeSpawn(world.finalizeSpawn(new BlockPos(entityout)), (ILivingEntityData)null);
                           if (entityin.hasCustomName()) {
                              entityout.setCustomName(entityin.getCustomName());
                              entityout.setCustomNameVisible(entityin.isCustomNameVisible());
                           }

                           world.addFreshEntity(entityout);
                           world.levelEvent((PlayerEntity)null, 1026, new BlockPos(entityout), 0);
                        }

                        flag = false;
                     }
                  }

                  if (flag && !ignoreKey) {
                     spawnInsider(entityin, world, tags);
                  }
               }

            }
         }
      }
   }

    public static void spawnInsider(LivingEntity entity, World world, CompoundNBT tags) {
        if (!SRPConfigMobs.inhooSEnabled && !SRPConfigMobs.inhooMEnabled) return;
        if (!(world instanceof ServerWorld)) return;
        ServerWorld serverWorld = (ServerWorld) world;
        if (tags.contains("srpcothimmunity")) {
            int key = tags.getInt("srpcothimmunity");
            if (key == 0) {
                entity.removeEffect(SRPPotions.COTH_E.get());
                return;
            }
            entity.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 100, 3, false, false));
            ++key;
            tags.putInt("srpcothimmunity", key);
            if (3 > key) return;
            float mass = getEntityArea(entity);
               if (SRPConfigSystems.generationUse) {
                  out.setHealth(out.getHealth() * getSimCOTHMod(SRPSaveData.get(world), world));
               }

               int range = 1;
               double i1 = (double)MathHelper.floor(out.getY() + 0.1);
               double l1 = out.getX();
               double i2 = out.getZ();
               int counttt = 0;
               count = 2;

               for(int k2 = -1 * range; k2 <= 1 * range && SRPConfig.paraGore; ++k2) {
                  for(int l2 = -1 * range; l2 <= 1 * range; ++l2) {
                     double i3 = l1 + (double)k2;
                     double l = i2 + (double)l2;
                     BlockPos blockpos = new BlockPos(i3, i1, l);
                     Block block = out.level.getBlockState(blockpos).getBlock();
                     Block blockDown = out.level.getBlockState(blockpos.below()).getBlock();
                     if (block == Blocks.AIR && blockDown != Blocks.AIR && world.getBlockState(blockpos.below()).isSolidRender() && blockDown != SRPBlocks.InfestedStain.get() && out.level.random.nextInt(4) == 0) {
                        out.level.setBlock(blockpos, SRPBlocks.goreSim.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.FLAT));
                        ++counttt;
                        if (counttt >= count) {
                           return;
            String targetId = (mass > 0.517D) ? "incompleteform_medium" : "incompleteform_small";
            EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(SRPMain.MOD_ID, targetId));
            if (type != null) {
                Entity out = type.spawn(serverWorld, null, null, entity.blockPosition(), SpawnReason.CONVERSION, false, false);
                if (out instanceof MobEntity && SRPConfig.convertedDespawn) {
                    ((MobEntity) out).setPersistenceRequired();
                }
            }
            entity.remove();
            world.levelEvent(null, 1026, entity.blockPosition(), 0);
        }
    }
            }

         }
      }
   }

    private static float getEntityArea(LivingEntity entity) {
        return entity.getBbWidth() * entity.getBbWidth() * entity.getBbHeight();
    }

   private static float getSimCOTHMod(SRPSaveData data, World world) {
      switch (data.getGeneration(SRPSaveData.getDimId(world))) {
         case 0:
            return SRPConfigSystems.generationCOTH0;
         case 1:
            return SRPConfigSystems.generationCOTH1;
         case 2:
            return SRPConfigSystems.generationCOTH2;
         case 3:
            return SRPConfigSystems.generationCOTH3;
         case 4:
            return SRPConfigSystems.generationCOTH4;
         case 5:
            return SRPConfigSystems.generationCOTH5;
         default:
            return 1.0F;
      }
   }

   public static boolean convertEntityFeral(LivingEntity entityin, CompoundNBT tags, boolean ignoreKey, String[] list) {
      World world = entityin.level;
      if (world.isClientSide) {
         return false;
      } else if (entityin == null) {
         return false;
      } else {
         if (tags.contains("srpcothimmunity")) {
            int key = tags.getInt("srpcothimmunity");
            if (key == 0 && !ignoreKey) {
               entityin.removeEffect(SRPPotions.COTH_E.get());
               return false;
            }

            entityin.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 100, 3, false, false));
            SRPMain.network.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(entityin.getX(), entityin.getY(), entityin.getZ(), entityin.orbHeight, entityin.height, (byte)1));
            ++key;
            tags.putInt("srpcothimmunity", key);
            if (key < 3 && !ignoreKey) {
               return false;
            }

            String mobname;
            try {
               mobname = EntityList.getType(entityin).toString();
            } catch (Exception e) {
               SRPMain.logger.log(Level.ERROR, "Problem while converting entity", e);
               spawnInsider(entityin, world, tags);
               return false;
            }

            boolean flag = true;

            for(String s : list) {
               String[] here = s.split(";");

               try {
                  if (here[0] == null || here[1] == null) {
                     spawnInsider(entityin, world, tags);
                     return false;
                  }
               } catch (Exception e) {
                  SRPMain.logger.log(Level.ERROR, "Problem while converting entity", e);
                  spawnInsider(entityin, world, tags);
                  return false;
               }

               if (here[0].equals(mobname)) {
                  Entity outOne = EntityList.create(new ResourceLocation(here[1]), world);
                  if (outOne == null) {
                     spawnInsider(entityin, world, tags);
                     return false;
                  }

                  if (outOne instanceof EntityPInfected) {
                     EntityPFeral gaa = ((EntityPInfected)outOne).getFeral(world);
                     if (gaa != null) {
                        outOne.remove();
                        gaa.copyPosition(entityin);
                        world.func_72900_e(entityin);
                        gaa.finalizeSpawn(world.finalizeSpawn(new BlockPos(gaa)), (ILivingEntityData)null);
                        if (entityin.hasCustomName()) {
                           gaa.setCustomName(entityin.getCustomName());
                           gaa.setCustomNameVisible(entityin.isCustomNameVisible());
                        }

                        world.addFreshEntity(gaa);
                        world.levelEvent((PlayerEntity)null, 1026, new BlockPos(gaa), 0);
                        gaa.particleStatus((byte)7);
                        gaa.cannotDespawn(SRPConfig.convertedDespawn);
                     } else {
                        EntityPInfected entityout = (EntityPInfected)outOne;
                        SRPSaveData.get(world).addNumberIDDataSpawn(entityout.getParasiteIDRegister());
                        entityout.copyPosition(entityin);
                        world.func_72900_e(entityin);
                        entityout.setHost(mobname);
                        entityout.finalizeSpawn(world.finalizeSpawn(new BlockPos(entityout)), (ILivingEntityData)null);
                        if (entityin.hasCustomName()) {
                           entityout.setCustomName(entityin.getCustomName());
                           entityout.setCustomNameVisible(entityin.isCustomNameVisible());
                        }

                        world.addFreshEntity(entityout);
                        world.levelEvent((PlayerEntity)null, 1026, new BlockPos(entityout), 0);
                        entityout.particleStatus((byte)7);
                        entityout.cannotDespawn(SRPConfig.convertedDespawn);
                        if (key >= 10) {
                           entityout.addEffect(new EffectInstance(SRPPotions.EPEL_E.get(), 600, 0, false, false));
                        }

                        AxisAlignedBB axisalignedbb = (new AxisAlignedBB(entityout.blockPosition())).inflate((double)14.0F);

                        for(LivingEntity mob : entityout.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
                           if (mob.hasEffect(SRPPotions.COTH_E.get())) {
                              tags = mob.getEntityData();
                              if (tags.contains("srpcothimmunity")) {
                                 key = tags.getInt("srpcothimmunity");
                                 if (key == 1 && mob.getEffect(SRPPotions.COTH_E.get()).getAmplifier() > 1) {
                                    ++key;
                                    tags.putInt("srpcothimmunity", key);
                                 }
                              }
                           }
                        }
                     }

                     return true;
                  }

                  if (outOne instanceof MobEntity) {
                     MobEntity entityout = (MobEntity)outOne;
                     entityout.copyPosition(entityin);
                     world.func_72900_e(entityin);
                     entityout.finalizeSpawn(world.finalizeSpawn(new BlockPos(entityout)), (ILivingEntityData)null);
                     if (entityin.hasCustomName()) {
                        entityout.setCustomName(entityin.getCustomName());
                        entityout.setCustomNameVisible(entityin.isCustomNameVisible());
                     }

                     world.addFreshEntity(entityout);
                     world.levelEvent((PlayerEntity)null, 1026, new BlockPos(entityout), 0);
                     return true;
                  }

                  flag = false;
               }
            }

            if (flag && !ignoreKey) {
               spawnInsider(entityin, world, tags);
            }
         }

         return false;
      }
   }

    public static boolean hijackEntity(LivingEntity entityin, String[] list) {
        if (entityin == null || entityin.level.isClientSide || !(entityin.level instanceof ServerWorld)) return false;
        ServerWorld serverWorld = (ServerWorld) entityin.level;
        ResourceLocation regName = entityin.getType().getRegistryName();
        if (regName == null) return false;
        String mobname = regName.toString();
        for (String s : list) {
            if (s == null) continue;
            String[] here = s.split(";");
            if (here.length <= 1 || here[0] == null || here[1] == null) return false;
            if (here[0].equals(mobname)) {
                EntityType<?> outType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(here[1]));
                if (outType == null) return false;
                Entity outOne = outType.spawn(serverWorld, null, null, entityin.blockPosition(), SpawnReason.CONVERSION, false, false);
                if (outOne instanceof MobEntity) {
                    MobEntity entityout = (MobEntity) outOne;
                    entityout.moveTo(entityin.getX(), entityin.getY(), entityin.getZ(), entityin.yRot, entityin.xRot);
                    if (entityin.hasCustomName()) {
                        entityout.setCustomName(entityin.getCustomName());
                        entityout.setCustomNameVisible(entityin.isCustomNameVisible());
                    }
                    if (SRPConfig.convertedDespawn) {
                        entityout.setPersistenceRequired();
                    }
                    entityin.remove();
                    serverWorld.levelEvent(null, 1026, entityout.blockPosition(), 0);
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean merge(LivingEntity entityin, int code, String name) {
        if (SRPConfigSystems.mergeMobTable.length == 0) return false;
        Random rand = new Random();
        if (!SRPConfigSystems.mergeRandom) {
            for (String entry : SRPConfigSystems.mergeMobTable) {
                if (entry != null) {
                    String[] entityC = entry.split(";");
                    int points = Integer.parseInt(entityC[1]);
                    if (points == code) {
                        spawnM(entityin, new String[]{entityC[0] + ";1;1"}, 7, true, name);
                        if (SRPConfigSystems.useEvolution) {
                            SRPSaveData.get(entityin.level).setTotalKills(SRPSaveData.getDimId(entityin.level), SRPConfigSystems.valueMerge, true, entityin.level, true);
                        }
                        return true;
                    }
                }
            }
        }
        int index = rand.nextInt(SRPConfigSystems.mergeMobTable.length);
        for (int limit = 0; 2 > limit; ++index) {
            if (index >= SRPConfigSystems.mergeMobTable.length) {
                index = 0;
                ++limit;
            }
            if (SRPConfigSystems.mergeMobTable[index] != null) {
                String[] entityC = SRPConfigSystems.mergeMobTable[index].split(";");
                spawnM(entityin, new String[]{entityC[0] + ";1;1"}, 7, true, name);
                if (SRPConfigSystems.useEvolution) {
                    SRPSaveData.get(entityin.level).setTotalKills(SRPSaveData.getDimId(entityin.level), SRPConfigSystems.valueMerge, true, entityin.level, true);
                }
                return true;
            }
        }
        return false;
    }

    @Nullable
    public static BlockPos getFloor(World worldIn, BlockPos pos, int loop) {
        if (loop <= 0) return null;
        --loop;
        if (worldIn.getBlockState(pos).isAir()) {
            return !worldIn.getBlockState(pos.below()).isAir() ? pos : getFloor(worldIn, pos.below(), loop);
        }
        return getFloor(worldIn, pos.above(), loop);
    }

    @Nullable
    public static BlockPos getFloorBuilding(World worldIn, BlockPos pos, int loop) {
        if (loop <= 0) return null;
        --loop;
        BlockState current = worldIn.getBlockState(pos);
        if (!current.getMaterial().isSolid()) {
            BlockState below = worldIn.getBlockState(pos.below());
            Block belowBlock = below.getBlock();
            if (below.getMaterial().isSolid()
                    && !(belowBlock instanceof BushBlock)
                    && !belowBlock.is(BlockTags.LEAVES)
                    && !belowBlock.is(BlockTags.LOGS)) {
                return pos;
            }
            return getFloorBuilding(worldIn, pos.below(), loop);
        }
        Block currentBlock = current.getBlock();
        if (!(currentBlock instanceof BushBlock)
                && !currentBlock.is(BlockTags.LEAVES)
                && !currentBlock.is(BlockTags.LOGS)) {
            return getFloorBuilding(worldIn, pos.above(), loop);
        }
        return getFloorBuilding(worldIn, pos.below(), loop);
    }

    public static boolean spawnTurrets(LivingEntity entityin, int range, byte type, int stage) {
        if (stage <= 2 || entityin.level.getDifficulty() == Difficulty.PEACEFUL) return false;
        if (!(entityin.level instanceof ServerWorld)) return false;
        ServerWorld world = (ServerWorld) entityin.level;
        Random rand = new Random();
        for (int limit = 0; 5 > limit; ++limit) {
            double randomx = (double) rand.nextInt(range) * (rand.nextBoolean() ? 1.0D : -1.0D);
            double randomz = (double) rand.nextInt(range) * (rand.nextBoolean() ? 1.0D : -1.0D);
            BlockPos floor = getFloor(world, new BlockPos(entityin.getX() + randomx, entityin.getY(), entityin.getZ() + randomz), 5);
            if (floor != null && world.getBlockState(floor.below()).getBlock() == SRPBlocks.InfestedStain.get()) {
                String turretId = (type == 1) ? "sentry" : "kyphosis";
                if ((type == 1 && !SRPConfigMobs.unvoEnabled) || (type == 2 && !SRPConfigMobs.tonroEnabled)) {
                    return false;
                }
                EntityType<?> turretType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(SRPMain.MOD_ID, turretId));
                if (turretType != null) {
                    Entity spawned = turretType.spawn(world, null, null, floor, SpawnReason.MOB_SUMMONED, false, false);
                    if (spawned instanceof MobEntity) {
                        ((MobEntity) spawned).setTarget(entityin);
                        return true;
                    }
                }
            }
        }
        return false;
    }

   public static void alertAllPlayerDim(World worldIn, String message, int warning) {
      if (worldIn != null) {
         List<PlayerEntity> playerEntityList = worldIn.players;
         SRPMain.network.sendToDimension(new SRPPacketMovingSound(warning), SRPSaveData.getDimId(worldIn));
         if (!message.equals("")) {
            for(PlayerEntity entityPlayer : playerEntityList) {
               entityPlayer.sendFailure(new StringTextComponent(message));
            }
         }

         if (warning == -7 && message.equals("Phase decreased")) {
            for(Entity entity : ((net.minecraft.world.server.ServerWorld)worldIn).getAllEntities()) {
               if (entity instanceof EntityParasiteBase) {
                  ((EntityParasiteBase)entity).addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 2400, 1, false, false));
               }
            }
         }

      }
   }

   public static void alertAllPlayerSer(World w, String message) {
      if (w != null) {
         for(ServerPlayerEntity entityPlayerMP : w.getServer().getPlayerList().getPlayers()) {
            entityPlayerMP.sendFailure(new StringTextComponent(message));
         }

      }
   }

   public static void alertAllPlayerSer(World w, String message, int warning) {
      if (w != null) {
         List<ServerPlayerEntity> playerEntityList = w.getServer().getPlayerList().getPlayers();
         SRPMain.network.sendToServer(new SRPPacketMovingSound(warning));

         for(ServerPlayerEntity entityPlayerMP : playerEntityList) {
            entityPlayerMP.sendFailure(new StringTextComponent(message));
         }

      }
   }

    public static void alertAllPlayerSer(String message, World w) {
        MinecraftServer server = w.getServer();
        if (server == null) return;
        for (ServerPlayerEntity player : server.getPlayerList().getPlayers()) {
            player.sendMessage(new StringTextComponent(message), player.getUUID());
        }
    }

    public static boolean spawnFromBlock(World world, String[] out, int range, BlockPos pos) {
         List<Entity> serverList = world.field_72996_f;
         int count = 0;
         int tenn = 0;

         for(int x = 0; x < serverList.size(); ++x) {
            if (serverList.get(x) instanceof EntityParasiteBase) {
               ++count;
               if (serverList.get(x) instanceof EntityTenn) {
                  ++tenn;
               }

               if (count > SRPConfig.worldMobCap) {
                  return false;
               }

               if (tenn > 5) {
                  return false;
               }
            }
         }
        if (world.isClientSide || !(world instanceof ServerWorld)) return false;
        ServerWorld serverWorld = (ServerWorld) world;
        Random rand = new Random();
        int index = rand.nextInt(out.length);
        for (int limit = 0; 2 > limit; ++index) {
            if (index >= out.length) {
                index = 0;
                ++limit;
            }
            if (out[index] != null) {
                String[] entityC = out[index].split(";");
                double chance = Double.parseDouble(entityC[1]);
                if (chance >= rand.nextDouble()) {
                    double randomx = (double) rand.nextInt(range) * (rand.nextBoolean() ? 1.0D : -1.0D);
                    double randomz = (double) rand.nextInt(range) * (rand.nextBoolean() ? 1.0D : -1.0D);
                    BlockPos helper = getFloor(world, new BlockPos(pos.getX() + randomx, pos.getY(), pos.getZ() + randomz), 3);
                    if (helper != null) {
                        EntityType<?> type = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(entityC[0]));
                        if (type != null) {
                            type.spawn(serverWorld, null, null, helper, SpawnReason.MOB_SUMMONED, false, false);
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

   public static void spawnBeckon(World world, DamageSource cause, EntityParasiteBase in) {
      if (!(in.orbHeight <= 1.0F) || !(in.height <= 1.0F)) {
         if (SRPConfigSystems.rsEnabled) {
            List<Entity> serverList = world.field_72996_f;
            int count = 0;

            for(Entity entity : serverList) {
               if (entity instanceof EntityPBeckon) {
                  ++count;
                  if (count > SRPConfig.nexusVenkrolCap || in.distanceToSqr(entity) < (double)(SRPConfig.nexusVenkrolDis * SRPConfig.nexusVenkrolDis)) {
                     return;
                  }
               }
            }

            SRPWorldData data = SRPWorldData.get(world);
            if (SRPConfigSystems.rsPlayer) {
               if (cause.getEntity() instanceof PlayerEntity) {
                  if (SRPConfigSystems.useEvolution) {
                     spawnBeckonE(data, world, in);
                  } else {
                     spawnBeckonNE(data, (double)SRPConfigSystems.rschance, world, in);
                  }
               }
            } else if (SRPConfigSystems.useEvolution) {
               spawnBeckonE(data, world, in);
            } else {
               spawnBeckonNE(data, (double)SRPConfigSystems.rschance, world, in);
            }
         }

      }
   }

   public static void leaveScent(World world, DamageSource cause, EntityParasiteBase in) {
      if (SRPConfigSystems.useScent) {
         if (SRPConfigSystems.scentPlayer) {
            if (!(cause.getEntity() instanceof PlayerEntity)) {
               return;
            }
         } else if (!(cause.getEntity() instanceof LivingEntity)) {
            return;
         }

         if (!(world.random.nextDouble() < SRPConfigSystems.scentDeathSpawning)) {
            if (!SRPConfigSystems.useEvolution || in.getPhaseCreated() >= SRPConfigSystems.evolutionOneMind || in.getLevelCreated() >= SRPConfigSystems.deveOnemindUse) {
               List<Entity> serverList = world.field_72996_f;
               int count = 0;

               for(Entity entity : serverList) {
                  if (entity instanceof EntityParasiticScent) {
                     ++count;
                  }
               }

               if (count <= SRPConfigSystems.scentCap) {
                  AxisAlignedBB axisalignedbb = (new AxisAlignedBB(in.getX(), in.getY(), in.getZ(), in.getX() + (double)1.0F, in.getY() + (double)1.0F, in.getZ() + (double)1.0F)).inflate((double)64.0F);

                  for(EntityParasiticScent mob : world.getEntitiesOfClass(EntityParasiticScent.class, axisalignedbb)) {
                     if (in.canSee(mob)) {
                        mob.increaseDanger(in.getCCDeathValue(), true);
                        mob.increaseActivity(1, true);
                        mob.setScentLife(mob.getScentLife() + 20 * SRPConfigSystems.scentLifeDeath);
                        mob.setScentReaction(getScentReactionBonus(in.getPhaseCreated()), false);
                        mob.setTargetToKill((LivingEntity)cause.getEntity(), true);
                        if (cause.getEntity() instanceof PlayerEntity) {
                           Entity source = cause.getEntity();
                           if (source instanceof PlayerEntity) {
                              ((PlayerEntity)source).displayClientMessage(new TranslationTextComponent("srp.msg.scent.closest_notified", new Object[0]), true);
                           }
                        }

                        return;
                     }
                  }

                  axisalignedbb = (new AxisAlignedBB(in.getX(), in.getY(), in.getZ(), in.getX() + (double)1.0F, in.getY() + (double)1.0F, in.getZ() + (double)1.0F)).inflate((double)64.0F);
                  List<Entity> moblist2 = world.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb);
                  int dangerValue = in.getCCDeathValue() + getScentBonus(in.getPhaseCreated());
                  if (moblist2.size() <= 3 && in.getPhaseCreated() >= 0 && in.getCCDeathValue() > 2) {
                     EntityParasiticScent nut = new EntityParasiticScent(world, 0, (LivingEntity)cause.getEntity());
                     nut.copyPosition(cause.getEntity());
                     nut.setScentLife(SRPConfigSystems.scentLifeObserver * 20);
                     nut.increaseDanger(dangerValue, true);
                     nut.setScentReaction(getScentReactionBonus(in.getPhaseCreated()), false);
                     world.addFreshEntity(nut);
                     nut.warnPlayers(new net.minecraft.util.text.TranslationTextComponent("srp.msg.scent.deployed_area").getString());
                  }

               }
            }
         }
      }
   }

    public static boolean spawnBiomassFromVomit(EntityParasiteBase parent, String[] mobList, @Nullable LivingEntity target) {
        return SummonM(parent, mobList, 3, target);
    }

   private static boolean getWorldBeckonSpawnLimit(EntityParasiteBase entityin) {
      int count = 0;

      for(Entity entity : entityin.getLevel().field_72996_f) {
         if (entity instanceof EntityParasiteBase) {
            ++count;
         }
      }

      int players = entityin.level.players.size();
      return count < SRPConfig.worldMobCap + players * SRPConfig.worldMobCapPlusPlayer + SRPConfig.worldBeckonSpawnsCap;
   }

    public static boolean spawnBiomassFromProjectile(EntityParasiteBase parent, String[] mobList, @Nullable LivingEntity target) {
        return SummonM(parent, mobList, 3, target);
    }

   public static void spawnBeckonNE(SRPWorldData data, double chance, World world, EntityParasiteBase in) {
      long worldT = world.getGameTime();
      long seconds = (worldT - SRPAttributes.lastTimeD1) / 20L;
      Random rand = new Random();
      if (rand.nextDouble() < chance && (long)SRPConfigSystems.rsCooldown < Math.abs(seconds)) {
         if (SRPConfigWorld.originActivated && data.nearestInfectionValue(in.blockPosition(), false) == -1) {
            return;
         }

         if (ParasiteSummon.SummonM(in, new String[]{getRSColony(data)}, 5, 10, in.getTarget())) {
            if (SRPConfigSystems.rsSounds) {
               if (SRPConfigSystems.disloGrowlNoise) {
                  if (SRPSaveData.get(world).getCurrentCode(SRPSaveData.getDimId(world), 15) == 0) {
                     in.playSound(SRPSounds.VENKROLSI.get(), 4.0F, 1.0F);
                  }
               } else {
                  in.playSound(SRPSounds.VENKROLSI.get(), 4.0F, 1.0F);
               }
            }

            SRPAttributes.lastTimeD1 = worldT;
         }
      }

   }

    public static String getRSColony(SRPWorldData data) {
        if (SRPConfigWorld.coloniesActivated) {
            int totalColonyPoints = data.totalColonyPoints(0);
            double bonus = (double) ((float) totalColonyPoints / SRPConfigWorld.colonyExtraRSChancePoint * SRPConfigWorld.colonyExtraRSChanceValue);
            if (bonus > 2.0D) {
                return "srparasites:beckon_siii;1;1";
            }
            if (bonus > 1.0D) {
                return "srparasites:beckon_sii;1;1";
            }
        }
        return "srparasites:beckon_si;1;1";
    }

   public static void spawnBeckonE(SRPWorldData data, World world, EntityParasiteBase in) {
      switch (SRPSaveData.get(world).getEvolutionPhase(SRPSaveData.getDimId(world))) {
         case 1:
            spawnBeckonNE(data, SRPConfigSystems.reinforcementSystemChanceOne, world, in);
            break;
         case 2:
            spawnBeckonNE(data, SRPConfigSystems.reinforcementSystemChanceTwo, world, in);
            break;
         case 3:
            spawnBeckonNE(data, SRPConfigSystems.reinforcementSystemChanceThree, world, in);
            break;
         case 4:
            spawnBeckonNE(data, SRPConfigSystems.reinforcementSystemChanceFour, world, in);
            break;
         case 5:
            spawnBeckonNE(data, SRPConfigSystems.reinforcementSystemChanceFive, world, in);
            break;
         case 6:
            spawnBeckonNE(data, SRPConfigSystems.reinforcementSystemChanceSix, world, in);
            break;
         case 7:
            spawnBeckonNE(data, SRPConfigSystems.reinforcementSystemChanceSeven, world, in);
            break;
         case 8:
            spawnBeckonNE(data, SRPConfigSystems.reinforcementSystemChanceEight, world, in);
            break;
         case 9:
            spawnBeckonNE(data, SRPConfigSystems.reinforcementSystemChanceNine, world, in);
            break;
         case 10:
            spawnBeckonNE(data, SRPConfigSystems.reinforcementSystemChanceTen, world, in);
      }

   }

   public static double getRSchance(World world) {
      switch (SRPSaveData.get(world).getEvolutionPhase(SRPSaveData.getDimId(world))) {
         case 1:
            return SRPConfigSystems.reinforcementSystemChanceOne;
         case 2:
            return SRPConfigSystems.reinforcementSystemChanceTwo;
         case 3:
            return SRPConfigSystems.reinforcementSystemChanceThree;
         case 4:
            return SRPConfigSystems.reinforcementSystemChanceFour;
         case 5:
            return SRPConfigSystems.reinforcementSystemChanceFive;
         case 6:
            return SRPConfigSystems.reinforcementSystemChanceSix;
         case 7:
            return SRPConfigSystems.reinforcementSystemChanceSeven;
         case 8:
            return SRPConfigSystems.reinforcementSystemChanceEight;
         case 9:
            return SRPConfigSystems.reinforcementSystemChanceNine;
         case 10:
            return SRPConfigSystems.reinforcementSystemChanceTen;
         default:
            return (double)0.0F;
      }
   }

   public static boolean alertOthers(EntityParasiteBase pin, LivingEntity target, World world, int loop) {
      return false;
   }

    public static int getScentBonus(byte in) {
        if (!SRPConfigSystems.useEvolution) return 1;
        switch (in) {
            case 0: return SRPConfigSystems.phaseScentBonusZero;
            case 1: return SRPConfigSystems.phaseScentBonusOne;
            case 2: return SRPConfigSystems.phaseScentBonusTwo;
            case 3: return SRPConfigSystems.phaseScentBonusThree;
            case 4: return SRPConfigSystems.phaseScentBonusFour;
            case 5: return SRPConfigSystems.phaseScentBonusFive;
            case 6: return SRPConfigSystems.phaseScentBonusSix;
            case 7: return SRPConfigSystems.phaseScentBonusSeven;
            case 8: return SRPConfigSystems.phaseScentBonusEight;
            default: return 1;
        }
    }

    public static byte getScentReactionBonus(byte in) {
        if (!SRPConfigSystems.useEvolution) return SRPConfigSystems.scentGoActive;
        switch (in) {
            case 0: return SRPConfigSystems.phaseScentReactionZero;
            case 1: return SRPConfigSystems.phaseScentReactionOne;
            case 2: return SRPConfigSystems.phaseScentReactionTwo;
            case 3: return SRPConfigSystems.phaseScentReactionThree;
            case 4: return SRPConfigSystems.phaseScentReactionFour;
            case 5: return SRPConfigSystems.phaseScentReactionFive;
            case 6: return SRPConfigSystems.phaseScentReactionSix;
            case 7: return SRPConfigSystems.phaseScentReactionSeven;
            case 8: return SRPConfigSystems.phaseScentReactionEight;
            default: return SRPConfigSystems.scentGoActive;
        }
    }

    public static Explosion createExplosion(World worldIn, @Nullable Entity entityIn, double x, double y, double z, float strength, boolean isSmoking) {
        Explosion.Mode mode = isSmoking ? Explosion.Mode.BREAK : Explosion.Mode.NONE;
        return worldIn.explode(entityIn, x, y, z, strength, mode);
    }

    public static void orbApplyEffects(LivingEntity target, EntityParasiteBase in, String[] effects, int mobs) {
        for (String i : effects) {
            if (i == null) continue;
            String[] here = i.split(";");
            if (6 > here.length || here[5] == null) {
                return;
            }

            Effect potionE = ForgeRegistries.POTIONS.getValue(new ResourceLocation(here[3]));
            if (potionE != null) {
                int self = Integer.parseInt(here[0]);
                int duration = Integer.parseInt(here[1]) * 20;
                int amp = Integer.parseInt(here[2]);
                int enemiesA = Integer.parseInt(here[4]);
                int enemiesD = Integer.parseInt(here[5]);
                if (enemiesA != 0) {
                    amp += mobs / enemiesA;
                }
                if (enemiesD != 0) {
                    duration += mobs / enemiesD * 20;
                }

                if (self == 1) {
                    in.addEffect(new EffectInstance(potionE, duration, amp, false, false));
                } else if (self == 2) {
                    if (target instanceof EntityParasiteBase) {
                        SRPPotions.applyStackPotion(potionE, target, duration, amp);
                    }
                } else if (!(target instanceof EntityParasiteBase)) {
                    SRPPotions.applyStackPotion(potionE, target, duration, amp);
                }
            }
        }
    }

    public static void checkColony(World world, DamageSource cause, com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable in) {
        if (!in.isOnFire() && SRPConfigWorld.coloniesActivated) {
            if (ParasiteEventWorld.numberofColonies(world) > 0) {
                double chance = 0.0D;
                EffectInstance link = in.getEffect(SRPPotions.LINK_E.get());
                if (link != null) {
                    chance = (double) (link.getAmplifier() + 1) * SRPConfigSystems.adapsChance;
                }

                if (ParasiteEventWorld.rangeOfColony(world, in.blockPosition(), true) != null || chance > world.random.nextDouble()) {
                    SRPWorldData data = SRPWorldData.get(world);
                    if (in.colonySpawned) {
                        in.removeCommonDamage(data.getMostCommonDamageS(), data.getMostCommonDamageI());
                    }

                    String da = in.getMostCommonDamage();
                    if (da == null) {
                        return;
                    }

                    data.addGlobalResistance(da);
                    SRPMain.NETWORK.send(
                            net.minecraftforge.fml.network.PacketDistributor.ALL.noArg(),
                            new com.example.scapeandrunparasites.network.SRPPacketParticle(in.getX(), in.getY(), in.getZ(), in.getBbWidth(), in.getBbHeight(), (byte) 4)
                    );
                }
            }
        }
    }

    public static boolean teleportDigging(EntityParasiteBase in, float maxHardness, BlockPos posIn, int range, int mini) {
        if (!in.hasEffect(Effects.MOVEMENT_SLOWDOWN)) {
            in.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 80, 4, false, false));
            return false;
        } else {
            Random rand = new Random();
            double x = (double) posIn.getX();
            double y = (double) posIn.getY();
            double z = (double) posIn.getZ();
            double randomx = (double) (rand.nextInt(range) + mini);
            double randomz = (double) (rand.nextInt(range) + mini);
            if (rand.nextInt(2) == 0) {
                randomx *= -1.0D;
            }
            if (rand.nextInt(2) == 0) {
                randomz *= -1.0D;
            }

            for (int limit = 0; 5 > limit; ++limit) {
                BlockPos pos = new BlockPos(x + randomx, y, z + randomz);
                pos = getFloor(in.level, pos, 5);
                if (pos != null && in.level.getBlockState(pos.below()).isSolidRender(in.level, pos.below())) {
                    float bHard = 0.0F;

                    for (int i = 1; 4 > i; ++i) {
                        BlockPos checkPos = pos.below(i);
                        BlockState state = in.level.getBlockState(checkPos);
                        float atm = state.getDestroySpeed(in.level, checkPos);
                        if (0.0F >= atm) {
                            return false;
                        }
                        bHard += atm;
                    }

                    if (bHard >= maxHardness) {
                        return false;
                    }

                    AxisAlignedBB axisalignedbb = (new AxisAlignedBB(
                            (double) pos.getX(), (double) pos.getY(), (double) pos.getZ(),
                            (double) (pos.getX() + 1), (double) (pos.getY() + 1), (double) (pos.getZ() + 1)))
                            .inflate(1.0D);

                    List moblist = in.level.getEntitiesOfClass(com.example.scapeandrunparasites.entity.monster.deterrent.EntityNak.class, axisalignedbb);
                    if (moblist.isEmpty()) {
                        in.moveTo((double) pos.getX() + 0.5D, (double) pos.getY(), (double) pos.getZ() + 0.5D, in.yRot, in.xRot);
                        return true;
                    }
                }

                randomx = (double) (rand.nextInt(range) + mini);
                randomz = (double) (rand.nextInt(range) + mini);
                if (rand.nextInt(2) == 0) {
                    randomx *= -1.0D;
                }
                if (rand.nextInt(2) == 0) {
                    randomz *= -1.0D;
                }
            }

            return false;
        }
    }

   public static EntityParasiteBase getRandomAssimilated(World world) {
      switch (world.random.nextInt(9)) {
         case 0:
            if (SRPConfigMobs.infbearEnabled) {
               return new EntityInfBear(world);
            }
            break;
         case 1:
            if (SRPConfigMobs.infcowEnabled) {
               return new EntityInfCow(world);
            }
            break;
         case 2:
            if (SRPConfigMobs.infendermanEnabled) {
               return new EntityInfEnderman(world);
            }
            break;
         case 3:
            if (SRPConfigMobs.infhorseEnabled) {
               return new EntityInfHorse(world);
            }
            break;
         case 4:
            if (SRPConfigMobs.infhumanEnabled) {
               return new EntityInfHuman(world);
            }
            break;
         case 5:
            if (SRPConfigMobs.infpigEnabled) {
               return new EntityInfPig(world);
            }
            break;
         case 6:
            if (SRPConfigMobs.infsheepEnabled) {
               return new EntityInfSheep(world);
            }
            break;
         case 7:
            if (SRPConfigMobs.infvillagerEnabled) {
               return new EntityInfVillager(world);
            }
            break;
         case 8:
            if (SRPConfigMobs.infwolfEnabled) {
               return new EntityInfWolf(world);
            }
      }

      return null;
   }

   public static EntityParasiteBase getRandomFeral(World world) {
      switch (world.random.nextInt(9)) {
         case 0:
            if (SRPConfigMobs.ferbearEnabled) {
               return new EntityFerBear(world);
            }
            break;
         case 1:
            if (SRPConfigMobs.fercowEnabled) {
               return new EntityFerCow(world);
            }
            break;
         case 2:
            if (SRPConfigMobs.ferendermanEnabled) {
               return new EntityFerEnderman(world);
            }
            break;
         case 3:
            if (SRPConfigMobs.ferhorseEnabled) {
               return new EntityFerHorse(world);
            }
            break;
         case 4:
            if (SRPConfigMobs.ferhumanEnabled) {
               return new EntityFerHuman(world);
            }
            break;
         case 5:
            if (SRPConfigMobs.ferpigEnabled) {
               return new EntityFerPig(world);
            }
            break;
         case 6:
            if (SRPConfigMobs.fersheepEnabled) {
               return new EntityFerSheep(world);
            }
            break;
         case 7:
            if (SRPConfigMobs.fervillagerEnabled) {
               return new EntityFerVillager(world);
            }
            break;
         case 8:
            if (SRPConfigMobs.ferwolfEnabled) {
               return new EntityFerWolf(world);
            }
      }

      return null;
   }

   public static EntityParasiteBase getRandomAssimara(World world) {
      switch (world.random.nextInt(9)) {
         case 1:
            if (SRPConfigMobs.fercowEnabled) {
               return new EntitySpeCow(world);
            }
            break;
         case 2:
            if (SRPConfigMobs.ferendermanEnabled) {
               return new EntitySpeEnderman(world);
            }
         case 3:
         case 5:
         case 6:
         default:
            break;
         case 4:
            if (SRPConfigMobs.ferhumanEnabled) {
               return new EntitySpeHuman(world);
            }
            break;
         case 7:
            if (SRPConfigMobs.fervillagerEnabled) {
               return new EntitySpeVillager(world);
            }
      }

      return null;
   }

   public static EntityParasiteBase getRandomPrimitive(World world) {
      switch (world.random.nextInt(11)) {
         case 0:
            if (SRPConfigMobs.emanaEnabled) {
               return new EntityEmana(world);
            }
            break;
         case 1:
            if (SRPConfigMobs.canraEnabled) {
               return new EntityCanra(world);
            }
            break;
         case 2:
            if (SRPConfigMobs.zetmoEnabled) {
               return new EntityBano(world);
            }
            break;
         case 3:
            if (SRPConfigMobs.shycoEnabled) {
               return new EntityShyco(world);
            }
            break;
         case 4:
            if (SRPConfigMobs.arachnidaEnabled) {
               return new EntityRanrac(world);
            }
            break;
         case 5:
            if (SRPConfigMobs.noglaEnabled) {
               return new EntityNogla(world);
            }
            break;
         case 6:
            if (SRPConfigMobs.hullEnabled) {
               return new EntityHull(world);
            }
            break;
         case 7:
            if (SRPConfigMobs.ikiEnabled) {
               return new EntityIki(world);
            }
            break;
         case 8:
            if (SRPConfigMobs.wymoEnabled) {
               return new EntityWymo(world);
            }
            break;
         case 9:
            if (SRPConfigMobs.zaaEnabled) {
               return new EntityZaa(world);
            }
            break;
         case 10:
            if (SRPConfigMobs.gimEnabled) {
               return new EntityGim(world);
            }
      }

      return null;
   }

   public static EntityParasiteBase getRandomAdapted(World world) {
      switch (world.random.nextInt(10)) {
         case 0:
            if (SRPConfigMobs.emanaEnabled) {
               return new EntityEmanaAdapted(world);
            }
            break;
         case 1:
            if (SRPConfigMobs.canraEnabled) {
               return new EntityCanraAdapted(world);
            }
            break;
         case 2:
            if (SRPConfigMobs.zetmoEnabled) {
               return new EntityBanoAdapted(world);
            }
            break;
         case 3:
            if (SRPConfigMobs.shycoEnabled) {
               return new EntityShycoAdapted(world);
            }
            break;
         case 4:
            if (SRPConfigMobs.arachnidaEnabled) {
               return new EntityRanracAdapted(world);
            }
            break;
         case 5:
            if (SRPConfigMobs.noglaEnabled) {
               return new EntityNoglaAdapted(world);
            }
            break;
         case 6:
            if (SRPConfigMobs.hullEnabled) {
               return new EntityHullAdapted(world);
            }
            break;
         case 7:
            if (SRPConfigMobs.wymoEnabled) {
               return new EntityWymoAdapted(world);
            }
            break;
         case 8:
            if (SRPConfigMobs.zaaEnabled) {
               return new EntityZaaAdapted(world);
            }
            break;
         case 9:
            if (SRPConfigMobs.gimEnabled) {
               return new EntityGimAdapted(world);
            }
      }

      return null;
   }

   public static EntityParasiteBase getRandomPure(World world) {
      switch (world.random.nextInt(7)) {
         case 0:
            if (SRPConfigMobs.alafhaEnabled) {
               return new EntityAlafha(world);
            }
            break;
         case 1:
            if (SRPConfigMobs.angedEnabled) {
               return new EntityAnged(world);
            }
            break;
         case 2:
            if (SRPConfigMobs.esorEnabled) {
               return new EntityEsor(world);
            }
            break;
         case 3:
            if (SRPConfigMobs.flogEnabled) {
               return new EntityFlog(world);
            }
            break;
         case 4:
            if (SRPConfigMobs.ganroEnabled) {
               return new EntityGanro(world);
            }
            break;
         case 5:
            if (SRPConfigMobs.ombooEnabled) {
               return new EntityOmboo(world);
            }
            break;
         case 6:
            if (SRPConfigMobs.orchEnabled) {
               return new EntityOrch(world);
            }
      }

      return null;
   }

   public static boolean spawnUnitFromRof(World world, LivingEntity target, BlockPos poss, String[] out, int min, int max) {
      poss = getFloor(world, poss, 10);
      if (poss == null) {
         return false;
      } else {
         EntityRof samuel = new EntityRof(world);
         samuel.setPos((double)poss.getX() + (double)0.5F, (double)poss.getY(), (double)poss.getZ() + (double)0.5F);
         if (!samuel.level.noCollision(samuel, samuel.getBoundingBox().expandTowards((double)1.0F, (double)7.0F, (double)1.0F)).isEmpty()) {
            samuel.remove();
            return false;
         } else {
            samuel.setMob(out);
            samuel.maxmob = max;
            samuel.minmob = min;
            samuel.setPeek(true);
            samuel.setBuried();
            samuel.setTarget(target);
            world.addFreshEntity(samuel);
            world.playSound((PlayerEntity)null, samuel.blockPosition(), SRPSounds.ROF_EMERGE.get(), SoundCategory.HOSTILE, 2.0F, 1.0F);
            world.broadcastEntityEvent(samuel, (byte)50);
            samuel.targetScent = target;
            if (target == null) {
               samuel.targetScent = samuel;
            }

            return true;
         }
      }
   }

   public static boolean disloNumber2(World world) {
      List<Entity> serverList = world.field_72996_f;
      int count = 0;
      LivingEntity in = null;

      for(int i = 0; i < serverList.size(); ++i) {
         if (serverList.get(i) instanceof LivingEntity && ((LivingEntity)serverList.get(i)).hasEffect(SRPPotions.JUGG_E)) {
            int atm = ((LivingEntity)serverList.get(i)).getEffect(SRPPotions.JUGG_E).getAmplifier();
            if (count <= atm) {
               count = atm;
               in = (LivingEntity)serverList.get(i);
            }
         }
      }

      if (in != null && count >= SRPConfigSystems.disloSummonByDeathKilling) {
         int loop = 0;
         Random rand = new Random();

         for(int count2 = SRPSaveData.get(world).getCurrentCode(SRPSaveData.getDimId(world), 2); loop < 10; ++loop) {
            double randomx = (double)rand.nextInt(4);
            double randomz = (double)rand.nextInt(4);
            if (rand.nextBoolean()) {
               randomx *= (double)-1.0F;
            }

            if (rand.nextBoolean()) {
               randomz *= (double)-1.0F;
            }

            if (spawnUnitFromRof(world, in, new BlockPos(in.getX() + randomx, in.getY(), in.getZ() + randomz), new String[]{disloNumber2A(count2, world.random)}, 0, 0)) {
               SRPSaveData.get(world).setCurrentCode(SRPSaveData.getDimId(world), 2, 0, 0, world, false, 0);
               return true;
            }
         }
      }

      return false;
   }

   private static String disloNumber2A(int dama, Random rand) {
      int cc = 0;

      for(int i = 0; i < SRPConfigSystems.disloSummonByDeathMobs.length; ++i) {
         if (SRPConfigSystems.disloSummonByDeathMobs[i] != null) {
            String[] here = SRPConfigSystems.disloSummonByDeathMobs[i].split(";");
            int min = Integer.parseInt(here[0]);
            if (min < dama && min > cc) {
               cc = min;
            }
         }
      }

      ArrayList<String> mobList = new ArrayList();

      for(int i = 0; i < SRPConfigSystems.disloSummonByDeathMobs.length; ++i) {
         if (SRPConfigSystems.disloSummonByDeathMobs[i] != null) {
            String[] here = SRPConfigSystems.disloSummonByDeathMobs[i].split(";");
            if (cc == Integer.parseInt(here[0])) {
               mobList.add(here[1]);
            }
         }
      }

      if (mobList.isEmpty()) {
         for(int i = 0; i < SRPConfigSystems.disloSummonByDeathMobs.length; ++i) {
            if (SRPConfigSystems.disloSummonByDeathMobs[i] != null) {
               String[] here = SRPConfigSystems.disloSummonByDeathMobs[i].split(";");
               if (here.length > 1) {
                  return here[1];
               }
            }
         }

         return "srparasites:warden";
      } else {
         return (String)mobList.get(rand.nextInt(mobList.size()));
      }
   }

   public static boolean disloNumber5(LivingEntity target, World world) {
      return false;
   }
}
