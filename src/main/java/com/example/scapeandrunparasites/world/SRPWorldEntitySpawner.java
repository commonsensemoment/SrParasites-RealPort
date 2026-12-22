package com.example.scapeandrunparasites.world;

import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.item.SRPSpawning;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.biome.BiomeParasiteBase;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.WeightedRandom;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.eventbus.api.Event;

public class SRPWorldEntitySpawner {
    private static final Set<ChunkPos> eligibleChunksForSpawning = Sets.newHashSet();
   private static int lock = 0;
   public static boolean triggerSPAWNING = false;
   public static int choiceNUMBER = 1;
   public static final int STAR_NORMAL = 0;
   public static final int STAR_COLD = 1;
   public static final int STAR_WARM = 2;
   public static int starType = 0;

   private static void debugSpawn(String msg) {
      if (SRPConfigSystems.debugSpawner) {
         SRPMain.logger.info("[SRP Spawner] " + msg);
      }

   }

   private static String posToString(BlockPos pos) {
      return "(" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")";
   }

   @Nullable
   private static String getSpawnFailureReason(MobEntity.SpawnPlacementType spawnPlacementTypeIn, World worldIn, BlockPos pos) {
      if (!worldIn.getWorldBorder().isWithinBounds(pos)) {
         return "outside world border";
      } else {
         BlockState iblockstate = worldIn.getBlockState(pos);
         if (spawnPlacementTypeIn == SpawnPlacementType.IN_WATER) {
            if (iblockstate.getMaterial() != Material.WATER) {
               return "spawn block is not water";
            } else if (worldIn.getBlockState(pos.below()).getMaterial() != Material.WATER) {
               return "block below is not water";
            } else {
               return worldIn.getBlockState(pos.above()).getMaterial() != Material.WATER ? "block above is not water" : null;
            }
         } else if (spawnPlacementTypeIn == SpawnPlacementType.IN_AIR) {
            if (iblockstate.getBlock() != Blocks.AIR) {
               return "spawn block is not air";
            } else {
               return worldIn.getBlockState(pos.above()).isRedstoneConductor() ? "block above is solid" : null;
            }
         } else {
            BlockPos blockpos = pos.below();
            BlockState state = worldIn.getBlockState(blockpos);
            if (!state.getBlock().canCreatureSpawn(state, worldIn, blockpos, spawnPlacementTypeIn)) {
               return "block below does not allow creature spawn: " + state.getBlock().getRegistryName();
            } else {
               Block block = state.getBlock();
               if (block != Blocks.BEDROCK && block != Blocks.field_180401_cv) {
                  if (!isValidEmptySpawnBlock(iblockstate)) {
                     return "spawn block is not empty/valid";
                  } else {
                     return !isValidEmptySpawnBlock(worldIn.getBlockState(pos.above())) ? "block above is not empty/valid" : null;
                  }
               } else {
                  return "block below is forbidden: " + block.getRegistryName();
               }
            }
         }
      }
   }

   public static int findChunksForSpawning(ServerWorld worldServerIn, boolean spawnHostileMobs, boolean spawnPeacefulMobs, boolean spawnOnSetTickRate) {
      return !SRPConfigWorld.originActivated ? findChunksForSpawningVanilla(worldServerIn, spawnHostileMobs, spawnPeacefulMobs, spawnOnSetTickRate) : findChunksForSpawningOrigin(worldServerIn, spawnHostileMobs, spawnPeacefulMobs, spawnOnSetTickRate);
   }

   public static int findChunksForSpawningVanilla(ServerWorld worldServerIn, boolean spawnHostileMobs, boolean spawnPeacefulMobs, boolean spawnOnSetTickRate) {
      if (!spawnHostileMobs && !spawnPeacefulMobs) {
         return 0;
      } else if (!SRPSpawning.totalParasites) {
         ++lock;
         if (lock > 30) {
            SRPSpawning.totalParasites = true;
            lock = 0;
         }

         return 0;
      } else {
         eligibleChunksForSpawning.clear();

         for(PlayerEntity entityplayer : worldServerIn.players) {
            if (!entityplayer.isSpectator()) {
               int j = MathHelper.floor(entityplayer.getX() / (double)16.0F);
               int k = MathHelper.floor(entityplayer.getZ() / (double)16.0F);

               for(int i1 = -8; i1 <= 8; ++i1) {
                  for(int j1 = -8; j1 <= 8; ++j1) {
                     boolean flag = i1 == -8 || i1 == 8 || j1 == -8 || j1 == 8;
                     ChunkPos chunkpos = new ChunkPos(i1 + j, j1 + k);
                     if (!eligibleChunksForSpawning.contains(chunkpos) && !flag && worldServerIn.getWorldBorder().isWithinBounds(chunkpos)) {
                        PlayerChunkMapEntry playerchunkmapentry = worldServerIn.func_184164_w().func_187301_b(chunkpos.x, chunkpos.z);
                        if (playerchunkmapentry != null && playerchunkmapentry.func_187274_e()) {
                           eligibleChunksForSpawning.add(chunkpos);
                        }
                     }
                  }
               }
            }
         }

         int j4 = 0;
         BlockPos blockpos1 = worldServerIn.getSharedSpawnPos();
         ArrayList<ChunkPos> shuffled = Lists.newArrayList(eligibleChunksForSpawning);
         Collections.shuffle(shuffled);
         BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos();

         label171:
         for(ChunkPos chunkpos1 : shuffled) {
            BlockPos blockpos = getRandomChunkPosition(worldServerIn, chunkpos1.x, chunkpos1.z);
            int k1 = blockpos.getX();
            int l1 = blockpos.getY();
            int i2 = blockpos.getZ();
            BlockState iblockstate = worldServerIn.getBlockState(blockpos);
            if (!iblockstate.isRedstoneConductor()) {
               int j2 = 0;

               for(int k2 = 0; k2 < 3; ++k2) {
                  int l2 = k1;
                  int i3 = l1;
                  int j3 = i2;
                  Biome.SpawnListEntry biome$spawnlistentry = null;
                  ILivingEntityData ientitylivingdata = null;
                  int l3 = MathHelper.ceil(Math.random() * (double)4.0F);

                  for(int i4 = 0; i4 < l3; ++i4) {
                     l2 += worldServerIn.random.nextInt(6) - worldServerIn.random.nextInt(6);
                     i3 += worldServerIn.random.nextInt(5) - worldServerIn.random.nextInt(5);
                     j3 += worldServerIn.random.nextInt(6) - worldServerIn.random.nextInt(6);
                     blockpos$mutableblockpos.set(l2, i3, j3);
                     float f = (float)l2 + 0.5F;
                     float f1 = (float)j3 + 0.5F;
                     if (!worldServerIn.hasNearbyAlivePlayer((double)f, (double)i3, (double)f1, (double)24.0F) && blockpos1.distSqr((double)f, (double)i3, (double)f1) >= (double)576.0F) {
                        if (biome$spawnlistentry == null) {
                           biome$spawnlistentry = getSpawnListEntryForTypeAt(worldServerIn, blockpos$mutableblockpos);
                           if (biome$spawnlistentry == null) {
                              break;
                           }
                        }

                        MobEntity.SpawnPlacementType ground = EntitySpawnPlacementRegistry.getPlacementType(biome$spawnlistentry.type);
                        if (ground == SpawnPlacementType.IN_AIR) {
                           BlockPos beforeAdjust = blockpos$mutableblockpos.immutable();
                           adjustAirSpawnPos(worldServerIn, blockpos$mutableblockpos);
                           if (!beforeAdjust.equals(blockpos$mutableblockpos)) {
                              debugSpawn("VANILLA adjusted air spawn pos from " + posToString(beforeAdjust) + " to " + posToString(blockpos$mutableblockpos) + " for " + biome$spawnlistentry.type.getSimpleName());
                           }
                        } else if (ground == SpawnPlacementType.IN_WATER) {
                           BlockPos beforeAdjust = blockpos$mutableblockpos.immutable();
                           adjustWaterSpawnPos(worldServerIn, blockpos$mutableblockpos);
                           if (!beforeAdjust.equals(blockpos$mutableblockpos)) {
                              debugSpawn("VANILLA adjusted water spawn pos from " + posToString(beforeAdjust) + " to " + posToString(blockpos$mutableblockpos) + " for " + biome$spawnlistentry.type.getSimpleName());
                           }
                        } else if (ground == SpawnPlacementType.ON_GROUND) {
                           BlockPos beforeAdjust = blockpos$mutableblockpos.immutable();
                           adjustGroundSpawnPos(worldServerIn, blockpos$mutableblockpos);
                           if (!beforeAdjust.equals(blockpos$mutableblockpos)) {
                              debugSpawn("VANILLA adjusted ground spawn pos from " + posToString(beforeAdjust) + " to " + posToString(blockpos$mutableblockpos) + " for " + biome$spawnlistentry.type.getSimpleName());
                           }
                        }

                        String failureReason = getSpawnFailureReason(ground, worldServerIn, blockpos$mutableblockpos);
                        if (failureReason != null) {
                           debugSpawn("VANILLA rejected location for " + biome$spawnlistentry.type.getSimpleName() + " at " + posToString(blockpos$mutableblockpos) + " | reason=" + failureReason);
                        } else {
                           EntityParasiteBase entityliving;
                           try {
                              entityliving = (EntityParasiteBase)biome$spawnlistentry.newInstance(worldServerIn);
                              entityliving.canSpawnSpawn = true;
                           } catch (Exception exception) {
                              debugSpawn("VANILLA failed to create entity instance for " + biome$spawnlistentry.type.getName() + " at " + posToString(blockpos$mutableblockpos) + " | reason=" + exception.getClass().getSimpleName() + ": " + exception.getMessage());
                              return j4;
                           }

                           float spawnX = (float)blockpos$mutableblockpos.getX() + 0.5F;
                           float spawnY = (float)blockpos$mutableblockpos.getY();
                           float spawnZ = (float)blockpos$mutableblockpos.getZ() + 0.5F;
                           entityliving.moveTo((double)spawnX, (double)spawnY, (double)spawnZ, worldServerIn.random.nextFloat() * 360.0F, 0.0F);
                           Event.Result canSpawn = ForgeEventFactory.canEntitySpawn(entityliving, worldServerIn, spawnX, spawnY, spawnZ, false);
                           boolean canSpawnHere = entityliving.checkSpawnRules();
                           boolean bypassForgeDenyForFloating = canSpawn == Result.DENY && (ground == SpawnPlacementType.IN_WATER || ground == SpawnPlacementType.IN_AIR) && canSpawnHere;
                           if (canSpawn != Result.DENY && (canSpawn != Result.DENY || bypassForgeDenyForFloating)) {
                              if (canSpawn == Result.ALLOW || bypassForgeDenyForFloating || canSpawn == Result.DEFAULT && canSpawnHere) {
                                 if (!ForgeEventFactory.doSpecialSpawn(entityliving, worldServerIn, spawnX, spawnY, spawnZ)) {
                                    ientitylivingdata = entityliving.finalizeSpawn(worldServerIn.finalizeSpawn(new BlockPos(entityliving)), ientitylivingdata);
                                 }

                                 if (entityliving.checkSpawnObstruction()) {
                                    ++j2;
                                    worldServerIn.addFreshEntity(entityliving);
                                    applyDebugGlow(entityliving);
                                    debugSpawn("VANILLA spawned " + entityliving.getString() + " at " + posToString(entityliving.blockPosition()) + " | packCount=" + j2 + " | glow=" + SRPConfigSystems.debugSpawner);
                                 } else {
                                    debugSpawn("VANILLA failed collision check for " + entityliving.getString() + " at " + posToString(blockpos$mutableblockpos));
                                    entityliving.remove();
                                 }

                                 if (j2 >= ForgeEventFactory.getMaxSpawnPackSize(entityliving)) {
                                    debugSpawn("VANILLA reached max pack size for " + entityliving.getString() + " at " + posToString(blockpos$mutableblockpos));
                                    continue label171;
                                 }
                              } else {
                                 debugSpawn("VANILLA getCanSpawnHere returned false | selected=" + biome$spawnlistentry.type.getName() + " | actualClass=" + entityliving.getClass().getName() + " | actualName=" + entityliving.getString() + " | pos=" + posToString(blockpos$mutableblockpos));
                              }
                           } else {
                              debugSpawn("VANILLA denied by Forge canEntitySpawn for " + entityliving.getString() + " at " + posToString(blockpos$mutableblockpos));
                           }

                           j4 += j2;
                        }
                     }
                  }
               }
            }
         }

         return j4;
      }
   }

   private static void adjustGroundSpawnPos(World worldIn, BlockPos.MutableBlockPos pos) {
      BlockPos adjusted = findGroundSpawnPos(worldIn, pos.immutable());
      pos.func_189533_g(adjusted);
   }

   private static void adjustAirSpawnPos(World worldIn, BlockPos.MutableBlockPos pos) {
      BlockPos adjusted = findAirSpawnPos(worldIn, pos.immutable());
      pos.func_189533_g(adjusted);
   }

   public static int findChunksForSpawningOrigin(ServerWorld worldServerIn, boolean spawnHostileMobs, boolean spawnPeacefulMobs, boolean spawnOnSetTickRate) {
      if (!spawnHostileMobs && !spawnPeacefulMobs) {
         return 0;
      } else if (!SRPSpawning.totalParasites) {
         ++lock;
         if (lock > 7) {
            SRPSpawning.totalParasites = true;
            lock = 0;
         }

         return 0;
      } else {
         eligibleChunksForSpawning.clear();
         SRPWorldData worldData = SRPWorldData.get(worldServerIn);
         SRPSaveData saveData225 = SRPSaveData.get(worldServerIn);
         SRPSaveData saveData72 = SRPSaveData.get(worldServerIn);
         boolean originsExist = worldData != null && !worldData.getorigins("x").isEmpty();
         boolean originlessAllowed = saveData225 != null && saveData225.getDeveLevel() >= SRPConfigSystems.deveOriginlessUse;

         for(PlayerEntity entityplayer : worldServerIn.players) {
            if (!entityplayer.isSpectator()) {
               int j = MathHelper.floor(entityplayer.getX() / (double)16.0F);
               int k = MathHelper.floor(entityplayer.getZ() / (double)16.0F);

               for(int i1 = -8; i1 <= 8; ++i1) {
                  for(int j1 = -8; j1 <= 8; ++j1) {
                     boolean flag = i1 == -8 || i1 == 8 || j1 == -8 || j1 == 8;
                     ChunkPos chunkpos = new ChunkPos(i1 + j, j1 + k);
                     if (!eligibleChunksForSpawning.contains(chunkpos) && !flag && worldServerIn.getWorldBorder().isWithinBounds(chunkpos)) {
                        PlayerChunkMapEntry playerchunkmapentry = worldServerIn.func_184164_w().func_187301_b(chunkpos.x, chunkpos.z);
                        if (playerchunkmapentry != null && playerchunkmapentry.func_187274_e()) {
                           eligibleChunksForSpawning.add(chunkpos);
                        }
                     }
                  }
               }
            }
         }

         filterEligibleChunksForOrigin(worldData, originsExist, originlessAllowed);
         if (eligibleChunksForSpawning.isEmpty()) {
            return 0;
         } else {
            int j4 = 0;
            BlockPos blockpos1 = worldServerIn.getSharedSpawnPos();
            ArrayList<ChunkPos> shuffled = Lists.newArrayList(eligibleChunksForSpawning);
            Collections.shuffle(shuffled, worldServerIn.random);
            BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos();

            label183:
            for(ChunkPos chunkpos1 : shuffled) {
               BlockPos blockpos = getRandomChunkPosition(worldServerIn, chunkpos1.x, chunkpos1.z);
               int k1 = blockpos.getX();
               int l1 = blockpos.getY();
               int i2 = blockpos.getZ();
               BlockState iblockstate = worldServerIn.getBlockState(blockpos);
               if (!iblockstate.isRedstoneConductor()) {
                  int j2 = 0;

                  for(int k2 = 0; k2 < 3; ++k2) {
                     int l2 = k1;
                     int i3 = l1;
                     int j3 = i2;
                     Biome.SpawnListEntry biome$spawnlistentry = null;
                     ILivingEntityData ientitylivingdata = null;
                     int l3 = 1 + worldServerIn.random.nextInt(4);

                     for(int i4 = 0; i4 < l3; ++i4) {
                        l2 += worldServerIn.random.nextInt(6) - worldServerIn.random.nextInt(6);
                        i3 += worldServerIn.random.nextInt(5) - worldServerIn.random.nextInt(5);
                        j3 += worldServerIn.random.nextInt(6) - worldServerIn.random.nextInt(6);
                        blockpos$mutableblockpos.set(l2, i3, j3);
                        float f = (float)l2 + 0.5F;
                        float f1 = (float)j3 + 0.5F;
                        if (!worldServerIn.hasNearbyAlivePlayer((double)f, (double)i3, (double)f1, (double)24.0F) && blockpos1.distSqr((double)f, (double)i3, (double)f1) >= (double)576.0F) {
                           if (biome$spawnlistentry == null) {
                              biome$spawnlistentry = getSpawnListEntryForTypeAtOrigin(worldServerIn, blockpos$mutableblockpos, saveData72, worldData, originsExist, originlessAllowed);
                              if (biome$spawnlistentry == null) {
                                 debugSpawn("ORIGIN no spawn entry available at " + posToString(blockpos$mutableblockpos));
                                 break;
                              }
                           }

                           MobEntity.SpawnPlacementType ground = EntitySpawnPlacementRegistry.getPlacementType(biome$spawnlistentry.type);
                           if (ground == SpawnPlacementType.IN_AIR) {
                              BlockPos beforeAdjust = SRPConfigSystems.debugSpawner ? blockpos$mutableblockpos.immutable() : null;
                              adjustAirSpawnPos(worldServerIn, blockpos$mutableblockpos);
                              if (beforeAdjust != null && !beforeAdjust.equals(blockpos$mutableblockpos)) {
                                 debugSpawn("ORIGIN adjusted air spawn pos from " + posToString(beforeAdjust) + " to " + posToString(blockpos$mutableblockpos) + " for " + biome$spawnlistentry.type.getSimpleName());
                              }
                           } else if (ground == SpawnPlacementType.IN_WATER) {
                              BlockPos beforeAdjust = SRPConfigSystems.debugSpawner ? blockpos$mutableblockpos.immutable() : null;
                              adjustWaterSpawnPos(worldServerIn, blockpos$mutableblockpos);
                              if (beforeAdjust != null && !beforeAdjust.equals(blockpos$mutableblockpos)) {
                                 debugSpawn("ORIGIN adjusted water spawn pos from " + posToString(beforeAdjust) + " to " + posToString(blockpos$mutableblockpos) + " for " + biome$spawnlistentry.type.getSimpleName());
                              }
                           } else if (ground == SpawnPlacementType.ON_GROUND) {
                              BlockPos beforeAdjust = SRPConfigSystems.debugSpawner ? blockpos$mutableblockpos.immutable() : null;
                              adjustGroundSpawnPos(worldServerIn, blockpos$mutableblockpos);
                              if (beforeAdjust != null && !beforeAdjust.equals(blockpos$mutableblockpos)) {
                                 debugSpawn("ORIGIN adjusted ground spawn pos from " + posToString(beforeAdjust) + " to " + posToString(blockpos$mutableblockpos) + " for " + biome$spawnlistentry.type.getSimpleName());
                              }
                           }

                           String failureReason = getSpawnFailureReason(ground, worldServerIn, blockpos$mutableblockpos);
                           if (failureReason != null) {
                              debugSpawn("ORIGIN rejected location for " + biome$spawnlistentry.type.getSimpleName() + " at " + posToString(blockpos$mutableblockpos) + " | reason=" + failureReason);
                           } else {
                              boolean withinOrigin = isPosWithinOrigin(worldServerIn, blockpos$mutableblockpos, worldData, originsExist, originlessAllowed);
                              if (!withinOrigin) {
                                 debugSpawn("ORIGIN adjusted position outside origin for " + biome$spawnlistentry.type.getSimpleName() + " at " + posToString(blockpos$mutableblockpos));
                              } else {
                                 EntityParasiteBase entityliving;
                                 try {
                                    entityliving = (EntityParasiteBase)biome$spawnlistentry.newInstance(worldServerIn);
                                    entityliving.canSpawnSpawn = true;
                                 } catch (Exception exception) {
                                    debugSpawn("ORIGIN failed to create entity instance for " + biome$spawnlistentry.type.getName() + " at " + posToString(blockpos$mutableblockpos) + " | reason=" + exception.getClass().getSimpleName() + ": " + exception.getMessage());
                                    return j4;
                                 }

                                 float spawnX = (float)blockpos$mutableblockpos.getX() + 0.5F;
                                 float spawnY = (float)blockpos$mutableblockpos.getY();
                                 float spawnZ = (float)blockpos$mutableblockpos.getZ() + 0.5F;
                                 entityliving.moveTo((double)spawnX, (double)spawnY, (double)spawnZ, worldServerIn.random.nextFloat() * 360.0F, 0.0F);
                                 Event.Result canSpawn = ForgeEventFactory.canEntitySpawn(entityliving, worldServerIn, spawnX, spawnY, spawnZ, false);
                                 boolean canSpawnHere = entityliving.checkSpawnRules();
                                 if (canSpawn == Result.DENY) {
                                    debugSpawn("ORIGIN denied by Forge canEntitySpawn for " + entityliving.getString() + " at " + posToString(blockpos$mutableblockpos));
                                 } else if (canSpawn == Result.ALLOW || canSpawn == Result.DEFAULT && canSpawnHere) {
                                    if (!ForgeEventFactory.doSpecialSpawn(entityliving, worldServerIn, spawnX, spawnY, spawnZ)) {
                                       ientitylivingdata = entityliving.finalizeSpawn(worldServerIn.finalizeSpawn(new BlockPos(entityliving)), ientitylivingdata);
                                    }

                                    if (entityliving.checkSpawnObstruction()) {
                                       ++j2;
                                       worldServerIn.addFreshEntity(entityliving);
                                       applyDebugGlow(entityliving);
                                       debugSpawn("ORIGIN spawned " + entityliving.getString() + " at " + posToString(entityliving.blockPosition()) + " | packCount=" + j2 + " | glow=" + SRPConfigSystems.debugSpawner);
                                    } else {
                                       debugSpawn("ORIGIN failed collision check for " + entityliving.getString() + " at " + posToString(blockpos$mutableblockpos));
                                       entityliving.remove();
                                    }

                                    if (j2 >= ForgeEventFactory.getMaxSpawnPackSize(entityliving)) {
                                       debugSpawn("ORIGIN reached max pack size for " + entityliving.getString() + " at " + posToString(blockpos$mutableblockpos));
                                       continue label183;
                                    }
                                 } else if (!canSpawnHere) {
                                    debugSpawn("ORIGIN getCanSpawnHere returned false | selected=" + biome$spawnlistentry.type.getName() + " | actualClass=" + entityliving.getClass().getName() + " | actualName=" + entityliving.getString() + " | pos=" + posToString(blockpos$mutableblockpos));
                                 } else {
                                    debugSpawn("ORIGIN spawn failed for " + entityliving.getString() + " at " + posToString(blockpos$mutableblockpos) + " | reason=unknown DEFAULT rejection");
                                 }

                                 j4 += j2;
                              }
                           }
                        }
                     }
                  }
               }
            }

            return j4;
         }
      }
   }

   private static boolean isPosWithinOrigin(World world, BlockPos pos) {
      SRPWorldData data = SRPWorldData.get(world);
      boolean originsExist = data != null && !data.getorigins("x").isEmpty();
      SRPSaveData saveData225 = SRPSaveData.get(world);
      boolean originlessAllowed = saveData225 != null && saveData225.getDeveLevel() >= SRPConfigSystems.deveOriginlessUse;
      return isPosWithinOrigin(world, pos, data, originsExist, originlessAllowed);
   }

   private static boolean isPosWithinOrigin(World world, BlockPos pos, SRPWorldData data, boolean originsExist, boolean originlessAllowed) {
      if (world.getBiome(pos) instanceof BiomeParasiteBase) {
         return true;
      } else if (data == null) {
         return false;
      } else {
         int a = data.nearestInfectionValue(pos, false);
         if (data.nearestColonyPosition(pos, true) != null) {
            return true;
         } else {
            return a > 0 || originsExist && originlessAllowed || !originsExist && !data.getTriggerMet();
         }
      }
   }

   private static boolean chunkIntersectsRadius2D(int chunkX, int chunkZ, int centerX, int centerZ, int radius) {
      if (radius <= 0) {
         return false;
      } else {
         int minX = chunkX << 4;
         int maxX = minX + 15;
         int minZ = chunkZ << 4;
         int maxZ = minZ + 15;
         int closestX = Math.max(minX, Math.min(centerX, maxX));
         int closestZ = Math.max(minZ, Math.min(centerZ, maxZ));
         long dx = (long)centerX - (long)closestX;
         long dz = (long)centerZ - (long)closestZ;
         long radiusSq = (long)radius * (long)radius;
         return dx * dx + dz * dz <= radiusSq;
      }
   }

   private static void filterEligibleChunksForOrigin(SRPWorldData data, boolean originsExist, boolean originlessAllowed) {
      if (originsExist && !originlessAllowed && data != null && !eligibleChunksForSpawning.isEmpty()) {
         ArrayList<Integer> originsX = data.getorigins("x");
         ArrayList<Integer> originsZ = data.getorigins("z");
         ArrayList<Integer> originsA = data.getorigins("a");
         int originCount = Math.min(originsX.size(), Math.min(originsZ.size(), originsA.size()));
         ArrayList<Integer> coloniesX = data.getColonies("x");
         ArrayList<Integer> coloniesY = data.getColonies("y");
         ArrayList<Integer> coloniesZ = data.getColonies("z");
         int colonyCount = Math.min(coloniesX.size(), Math.min(coloniesY.size(), coloniesZ.size()));
         int[] colonyRadii = new int[colonyCount];

         for(int i = 0; i < colonyCount; ++i) {
            BlockPos colonyPos = new BlockPos((Integer)coloniesX.get(i), (Integer)coloniesY.get(i), (Integer)coloniesZ.get(i));
            colonyRadii[i] = Math.max(0, data.getColonyDistanceSpreadByPosition(colonyPos, false));
         }

         Iterator<ChunkPos> chunkIterator = eligibleChunksForSpawning.iterator();

         while(chunkIterator.hasNext()) {
            ChunkPos chunkPos = (ChunkPos)chunkIterator.next();
            boolean inRange = false;

            for(int i = 0; i < originCount; ++i) {
               if (chunkIntersectsRadius2D(chunkPos.x, chunkPos.z, (Integer)originsX.get(i), (Integer)originsZ.get(i), (Integer)originsA.get(i))) {
                  inRange = true;
                  break;
               }
            }

            if (!inRange) {
               for(int i = 0; i < colonyCount; ++i) {
                  if (chunkIntersectsRadius2D(chunkPos.x, chunkPos.z, (Integer)coloniesX.get(i), (Integer)coloniesZ.get(i), colonyRadii[i])) {
                     inRange = true;
                     break;
                  }
               }
            }

            if (!inRange) {
               chunkIterator.remove();
            }
         }

      }
   }

    private static BlockPos getRandomChunkPosition(World worldIn, int x, int z) {
        int i = x * 16 + worldIn.random.nextInt(16);
        int j = z * 16 + worldIn.random.nextInt(16);
        int topY = chunk.getHeight(Heightmap.Type.WORLD_SURFACE, i & 15, j & 15);
      int minY = 1;
      int maxY = Math.max(minY + 1, worldIn.getHeight() - 2);
      int l = minY + worldIn.random.nextInt(maxY - minY + 1);
        return new BlockPos(i, l, j);
    }

    @Nullable
    public static MobSpawnInfo.Spawners getSpawnListEntryForTypeAt(ServerWorld worldServerIn, BlockPos pos) {
      SRPSaveData dat = SRPSaveData.get(worldServerIn);
      int id = SRPSaveData.getDimId(worldServerIn);
      if (dat == null) {
         debugSpawn("No spawn entry: save data unavailable in dim " + id + " at " + posToString(pos));
         return null;
      } else if (SRPConfigWorld.originActivated) {
         SRPWorldData data = SRPWorldData.get(worldServerIn);
         boolean originsExist = data != null && !data.getorigins("x").isEmpty();
         SRPSaveData saveData225 = SRPSaveData.get(worldServerIn);
         boolean originlessAllowed = saveData225 != null && saveData225.getDeveLevel() >= SRPConfigSystems.deveOriginlessUse;
         return getSpawnListEntryForTypeAtOrigin(worldServerIn, pos, dat, data, originsExist, originlessAllowed);
      } else {
         List<Biome.SpawnListEntry> list = SRPSpawning.getSpawns(worldServerIn, id, dat.getEvolutionPhase(id), dat);
         Biome.SpawnListEntry chosen = list != null && !list.isEmpty() ? (Biome.SpawnListEntry)WeightedRandom.getRandomItem(worldServerIn.random, list) : null;
         if (chosen == null) {
            debugSpawn("Spawn list empty/null in dim " + id + " at " + posToString(pos) + " | originActivated=false | phase=" + dat.getEvolutionPhase(id));
         } else {
            debugSpawn("Selected spawn entry " + chosen.type.getSimpleName() + " in dim " + id + " at " + posToString(pos) + " | originActivated=false | phase=" + dat.getEvolutionPhase(id));
    }
         return chosen;
      }
   }

   @Nullable
   private static Biome.SpawnListEntry getSpawnListEntryForTypeAtOrigin(ServerWorld worldServerIn, BlockPos pos, SRPSaveData dat, SRPWorldData data, boolean originsExist, boolean originlessAllowed) {
      int id = SRPSaveData.getDimId(worldServerIn);
      if (!isPosWithinOrigin(worldServerIn, pos, data, originsExist, originlessAllowed)) {
         debugSpawn("ORIGIN position rejected (not within origin) at " + posToString(pos));
         return null;
      } else {
         byte phase = dat.getEvolutionPhase(id);
         if (phase == -1) {
            if (!originsExist) {
               return null;
            } else {
               List<Biome.SpawnListEntry> list = SRPSpawning.getSpawns(worldServerIn, id, phase, dat);
               Biome.SpawnListEntry chosen = list != null && !list.isEmpty() ? (Biome.SpawnListEntry)WeightedRandom.getRandomItem(worldServerIn.random, list) : null;
               if (chosen == null) {
                  debugSpawn("Spawn list empty/null in dim " + id + " at " + posToString(pos) + " | originActivated=true | phase=" + phase + " | outbreak=true");
               } else {
                  debugSpawn("Selected spawn entry " + chosen.type.getSimpleName() + " in dim " + id + " at " + posToString(pos) + " | originActivated=true | phase=" + phase + " | outbreak=true");
               }

               return chosen;
            }
         } else {
            int phaseToUse = originsExist ? phase : 0;
            List<Biome.SpawnListEntry> list = SRPSpawning.getSpawns(worldServerIn, id, phaseToUse, dat);
            Biome.SpawnListEntry chosen = list != null && !list.isEmpty() ? (Biome.SpawnListEntry)WeightedRandom.getRandomItem(worldServerIn.random, list) : null;
            if (chosen == null) {
               debugSpawn("Spawn list empty/null in dim " + id + " at " + posToString(pos) + " | originActivated=true | phase=" + phaseToUse + (originsExist ? " | originsPresent=true" : " | forcedPhase=0 | noOrigins=true"));
            } else {
               debugSpawn("Selected spawn entry " + chosen.type.getSimpleName() + " in dim " + id + " at " + posToString(pos) + " | originActivated=true | phase=" + phaseToUse + (originsExist ? " | originsPresent=true" : " | forcedPhase=0 | noOrigins=true"));
            }

            return chosen;
         }
      }
   }

    public static boolean canCreatureTypeSpawnAtLocation(EntitySpawnPlacementRegistry.PlacementType spawnPlacementTypeIn, World worldIn, BlockPos pos, @Nullable EntityType<?> entityType) {
      return getSpawnFailureReason(spawnPlacementTypeIn, worldIn, pos) == null;
    }

   public static boolean canCreatureTypeSpawnBody(MobEntity.SpawnPlacementType spawnPlacementTypeIn, World worldIn, BlockPos pos) {
      return canCreatureTypeSpawnAtLocation(spawnPlacementTypeIn, worldIn, pos);
   }

   public static boolean isValidEmptySpawnBlock(BlockState state) {
      if (state.func_185898_k()) {
         return false;
      } else if (state.func_185897_m()) {
         return false;
      } else if (state.getMaterial().isLiquid()) {
         return false;
      } else {
         return !BlockRailBase.func_176563_d(state);
      }
   }

   private static BlockPos findGroundSpawnPos(World worldIn, BlockPos start) {
      BlockPos best = null;
      int bestDist = Integer.MAX_VALUE;
      int minY = Math.max(1, start.getY() - 12);
      int maxY = Math.min(worldIn.getHeight() - 2, start.getY() + 12);

      for(int y = minY; y <= maxY; ++y) {
         BlockPos candidate = new BlockPos(start.getX(), y, start.getZ());
         BlockPos below = candidate.below();
         BlockState belowState = worldIn.getBlockState(below);
         BlockState atState = worldIn.getBlockState(candidate);
         BlockState aboveState = worldIn.getBlockState(candidate.above());
         Block belowBlock = belowState.getBlock();
         boolean validFloor = !belowState.getMaterial().isLiquid() && belowBlock != Blocks.AIR && belowBlock != Blocks.OAK_LEAVES && belowBlock != Blocks.ACACIA_LEAVES && belowBlock != Blocks.BEDROCK && belowBlock != Blocks.field_180401_cv && belowBlock.canCreatureSpawn(belowState, worldIn, below, SpawnPlacementType.ON_GROUND);
         boolean openAt = isValidEmptySpawnBlock(atState);
         boolean openAbove = isValidEmptySpawnBlock(aboveState);
         if (validFloor && openAt && openAbove) {
            int dist = Math.abs(y - start.getY());
            if (dist < bestDist) {
               bestDist = dist;
               best = candidate;
            }
         }
      }

      return best != null ? best : start;
   }

   private static void applyDebugGlow(MobEntity entityliving) {
      if (SRPConfigSystems.debugSpawner && entityliving != null) {
         entityliving.addEffect(new EffectInstance(Effects.LEVITATION, 1200, 0, false, false));
      }
   }

   private static BlockPos findWaterSpawnPos(World worldIn, BlockPos start) {
      int x = start.getX();
      int z = start.getZ();
      BlockPos top = worldIn.getHeightmapPos(new BlockPos(x, 0, z));
      int topY = Math.max(1, top.getY() + 2);
      BlockPos best = null;
      int bestDist = Integer.MAX_VALUE;

      for(int y = 1; y <= topY; ++y) {
         BlockPos pos = new BlockPos(x, y, z);
         BlockState at = worldIn.getBlockState(pos);
         BlockState below = worldIn.getBlockState(pos.below());
         BlockState above = worldIn.getBlockState(pos.above());
         boolean valid = at.getMaterial() == Material.WATER && below.getMaterial() == Material.WATER && above.getMaterial() == Material.WATER;
         if (valid) {
            int dist = Math.abs(y - start.getY());
            if (dist < bestDist) {
               bestDist = dist;
               best = pos;
            }
         }
      }

      return best != null ? best : start;
   }

   private static void adjustWaterSpawnPos(World worldIn, BlockPos.MutableBlockPos pos) {
      BlockPos adjusted = findWaterSpawnPos(worldIn, pos.immutable());
      pos.func_189533_g(adjusted);
   }

   private static BlockPos findAirSpawnPos(World worldIn, BlockPos start) {
      int x = start.getX();
      int z = start.getZ();
      int topY = worldIn.getHeightmapPos(new BlockPos(x, 0, z)).getY();
      int minY = Math.max(2, topY + 8);
      int maxY = Math.min(SRPConfigWorld.spawnerSKYLimitUp, worldIn.getHeight() - 2);
      if (maxY < minY) {
         return start;
      } else {
         List<BlockPos> validPositions = new ArrayList();

         for(int y = minY; y <= maxY; ++y) {
            BlockPos pos = new BlockPos(x, y, z);
            BlockState at = worldIn.getBlockState(pos);
            boolean valid = at.getBlock() == Blocks.AIR && worldIn.getBlockState(pos.above()).getBlock() == Blocks.AIR && worldIn.getBlockState(pos.below()).getBlock() == Blocks.AIR;
            if (valid) {
               validPositions.add(pos);
            }
         }

         if (validPositions.isEmpty()) {
            return start;
         } else {
            return (BlockPos)validPositions.get(worldIn.random.nextInt(validPositions.size()));
         }
      }
   }
}
