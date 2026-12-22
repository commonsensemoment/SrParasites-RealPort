package com.example.scapeandrunparasites.world;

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
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.EntityPredicates;
import net.minecraft.util.WeightedRandom;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.eventbus.api.Event;

public class SRPWorldParasiteSpawner {
   private static final Set<ChunkPos> eligibleChunksForSpawning = Sets.newHashSet();
   private static int lock = 0;
   private static int originC = 0;
   public static boolean triggerSPAWNING = false;
   public static int choiceNUMBER = 1;

   public static int findChunksForSpawning(ServerWorld worldServerIn, boolean spawnHostileMobs, boolean spawnPeacefulMobs, boolean spawnOnSetTickRate) {
      return !SRPConfigWorld.originActivated ? findChunksForSpawningVanilla(worldServerIn, spawnHostileMobs, spawnPeacefulMobs, spawnOnSetTickRate) : findChunksForSpawningOrigin(worldServerIn, spawnHostileMobs, spawnPeacefulMobs, spawnOnSetTickRate);
   }

   public static int findChunksForSpawningVanilla(ServerWorld worldServerIn, boolean spawnHostileMobs, boolean spawnPeacefulMobs, boolean spawnOnSetTickRate) {
      if (!spawnHostileMobs && !spawnPeacefulMobs) {
         return 0;
      } else if (!SRPSpawning.totalParasites) {
         ++lock;
         if (lock > 40) {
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

         label124:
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
                     i3 += worldServerIn.random.nextInt(1) - worldServerIn.random.nextInt(1);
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
                           PlayerEntity closest = getClosestPlayer((double)f, (double)i3, (double)f1, (double)24.0F, worldServerIn);
                           if (closest != null) {
                              double base = closest.getY();
                              double randomOff = (double)(worldServerIn.random.nextInt(21) - 10);
                              base = Math.max(base, (double)worldServerIn.isFlat().func_76067_t().getMinimumSpawnHeight(worldServerIn) / (double)2.0F);
                              base = Math.min(base, (double)SRPConfigWorld.spawnerSKYLimitUp);
                              blockpos$mutableblockpos.func_189532_c((double)l2, base + randomOff, (double)j3);
                           }
                        }

                        if (canCreatureTypeSpawnAtLocation(ground, worldServerIn, blockpos$mutableblockpos)) {
                           EntityParasiteBase entityliving;
                           try {
                              entityliving = (EntityParasiteBase)biome$spawnlistentry.newInstance(worldServerIn);
                              entityliving.canSpawnSpawn = true;
                           } catch (Exception var32) {
                              return j4;
                           }

                           entityliving.moveTo((double)f, (double)i3, (double)f1, worldServerIn.random.nextFloat() * 360.0F, 0.0F);
                           Event.Result canSpawn = ForgeEventFactory.canEntitySpawn(entityliving, worldServerIn, f, (float)i3, f1, false);
                           if (canSpawn == Result.ALLOW || canSpawn == Result.DEFAULT && entityliving.checkSpawnRules()) {
                              if (!ForgeEventFactory.doSpecialSpawn(entityliving, worldServerIn, f, (float)i3, f1)) {
                                 ientitylivingdata = entityliving.finalizeSpawn(worldServerIn.finalizeSpawn(new BlockPos(entityliving)), ientitylivingdata);
                              }

                              if (entityliving.checkSpawnObstruction()) {
                                 ++j2;
                                 worldServerIn.addFreshEntity(entityliving);
                              } else {
                                 entityliving.remove();
                              }

                              if (j2 >= ForgeEventFactory.getMaxSpawnPackSize(entityliving)) {
                                 continue label124;
                              }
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
            Collections.shuffle(shuffled);
            BlockPos.MutableBlockPos blockpos$mutableblockpos = new BlockPos.MutableBlockPos();

            label138:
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
                        i3 += worldServerIn.random.nextInt(1) - worldServerIn.random.nextInt(1);
                        j3 += worldServerIn.random.nextInt(6) - worldServerIn.random.nextInt(6);
                        blockpos$mutableblockpos.set(l2, i3, j3);
                        float f = (float)l2 + 0.5F;
                        float f1 = (float)j3 + 0.5F;
                        if (!worldServerIn.hasNearbyAlivePlayer((double)f, (double)i3, (double)f1, (double)24.0F) && blockpos1.distSqr((double)f, (double)i3, (double)f1) >= (double)576.0F) {
                           if (biome$spawnlistentry == null) {
                              biome$spawnlistentry = getSpawnListEntryForTypeAtOrigin(worldServerIn, blockpos$mutableblockpos, saveData72, worldData, originsExist, originlessAllowed);
                              if (biome$spawnlistentry == null) {
                                 break;
                              }
                           }

                           MobEntity.SpawnPlacementType ground = EntitySpawnPlacementRegistry.getPlacementType(biome$spawnlistentry.type);
                           if (ground == SpawnPlacementType.IN_AIR) {
                              if (worldServerIn.random.nextDouble() <= 0.7) {
                                 continue;
                              }

                              PlayerEntity closest = getClosestPlayer((double)f, (double)i3, (double)f1, (double)24.0F, worldServerIn);
                              if (closest != null) {
                                 double base = closest.getY();
                                 double randomOff = (double)(worldServerIn.random.nextInt(21) - 10);
                                 base = Math.max(base, (double)worldServerIn.isFlat().func_76067_t().getMinimumSpawnHeight(worldServerIn) / (double)2.0F);
                                 base = Math.min(base, (double)SRPConfigWorld.spawnerSKYLimitUp);
                                 blockpos$mutableblockpos.func_189532_c((double)l2, base + randomOff, (double)j3);
                              }
                           }

                           if (canCreatureTypeSpawnAtLocation(ground, worldServerIn, blockpos$mutableblockpos)) {
                              EntityParasiteBase entityliving;
                              try {
                                 entityliving = (EntityParasiteBase)biome$spawnlistentry.newInstance(worldServerIn);
                                 entityliving.canSpawnSpawn = true;
                              } catch (Exception var37) {
                                 return j4;
                              }

                              entityliving.moveTo((double)f, (double)i3, (double)f1, worldServerIn.random.nextFloat() * 360.0F, 0.0F);
                              entityliving.moveTo((double)f, (double)blockpos$mutableblockpos.getY(), (double)f1, worldServerIn.random.nextFloat() * 360.0F, 0.0F);
                              Event.Result canSpawn = ForgeEventFactory.canEntitySpawn(entityliving, worldServerIn, f, (float)i3, f1, false);
                              if (canSpawn == Result.ALLOW || canSpawn == Result.DEFAULT && entityliving.checkSpawnRules()) {
                                 if (!ForgeEventFactory.doSpecialSpawn(entityliving, worldServerIn, f, (float)i3, f1)) {
                                    ientitylivingdata = entityliving.finalizeSpawn(worldServerIn.finalizeSpawn(new BlockPos(entityliving)), ientitylivingdata);
                                 }

                                 if (entityliving.checkSpawnObstruction()) {
                                    ++j2;
                                    worldServerIn.addFreshEntity(entityliving);
                                 } else {
                                    entityliving.remove();
                                 }

                                 if (j2 >= ForgeEventFactory.getMaxSpawnPackSize(entityliving)) {
                                    continue label138;
                                 }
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
   }

   @Nullable
   private static PlayerEntity getClosestPlayer(double x, double y, double z, double distance, World world) {
      double d0 = (double)-1.0F;
      PlayerEntity entityplayer = null;

      for(PlayerEntity entityPlayer : world.players) {
         if (EntityPredicates.NO_CREATIVE_OR_SPECTATOR.apply(entityPlayer)) {
            double d1 = entityPlayer.distanceToSqr(x, y, z);
            if (d1 > distance * distance && (d0 == (double)-1.0F || d1 < d0)) {
               d0 = d1;
               entityplayer = entityPlayer;
            }
         }
      }

      return entityplayer;
   }

   private static BlockPos getRandomChunkPosition(World worldIn, int x, int z) {
      Chunk chunk = worldIn.getChunk(x, z);
      int i = x * 16 + worldIn.random.nextInt(16);
      int j = z * 16 + worldIn.random.nextInt(16);
      int k = MathHelper.roundUp(chunk.func_177433_f(new BlockPos(i, 0, j)) + 1, 16);
      int l = worldIn.random.nextInt(Math.max(1, k > 0 ? k : chunk.getHighestSectionPosition() + 16 - 1));
      return new BlockPos(i, l, j);
   }

   public static boolean canCreatureTypeSpawnAtLocation(MobEntity.SpawnPlacementType spawnPlacementTypeIn, World worldIn, BlockPos pos) {
      return !worldIn.getWorldBorder().isWithinBounds(pos) ? false : canCreatureTypeSpawnBody(spawnPlacementTypeIn, worldIn, pos);
   }

   public static boolean canCreatureTypeSpawnBody(MobEntity.SpawnPlacementType spawnPlacementTypeIn, World worldIn, BlockPos pos) {
      BlockState iblockstate = worldIn.getBlockState(pos);
      if (spawnPlacementTypeIn == SpawnPlacementType.IN_WATER) {
         return iblockstate.getMaterial() == Material.WATER && worldIn.getBlockState(pos.below()).getMaterial() == Material.WATER && !worldIn.getBlockState(pos.above()).isRedstoneConductor();
      } else if (spawnPlacementTypeIn == SpawnPlacementType.IN_AIR) {
         return iblockstate.getBlock() == Blocks.AIR && worldIn.getBlockState(pos.below()).getBlock() == Blocks.AIR && worldIn.getBlockState(pos.above()).getBlock() == Blocks.AIR;
      } else {
         BlockPos blockpos = pos.below();
         BlockState state = worldIn.getBlockState(blockpos);
         if (!state.getBlock().canCreatureSpawn(state, worldIn, blockpos, spawnPlacementTypeIn)) {
            return false;
         } else {
            Block block = worldIn.getBlockState(blockpos).getBlock();
            boolean flag = block != Blocks.BEDROCK && block != Blocks.field_180401_cv;
            return flag && isValidEmptySpawnBlock(iblockstate) && isValidEmptySpawnBlock(worldIn.getBlockState(pos.above()));
         }
      }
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

   @Nullable
   public static Biome.SpawnListEntry getSpawnListEntryForTypeAt(ServerWorld worldServerIn, BlockPos pos) {
      SRPSaveData dat = SRPSaveData.get(worldServerIn);
      int id = SRPSaveData.getDimId(worldServerIn);
      if (dat == null) {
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
         return chosen;
      }
   }

   @Nullable
   private static Biome.SpawnListEntry getSpawnListEntryForTypeAtOrigin(ServerWorld worldServerIn, BlockPos pos, SRPSaveData dat, SRPWorldData data, boolean originsExist, boolean originlessAllowed) {
      int id = SRPSaveData.getDimId(worldServerIn);
      if (!isPosWithinOrigin(worldServerIn, pos, data, originsExist, originlessAllowed)) {
         return null;
      } else {
         byte phase = dat.getEvolutionPhase(id);
         if (phase == -1) {
            if (!originsExist) {
               return null;
            } else {
               List<Biome.SpawnListEntry> list = SRPSpawning.getSpawns(worldServerIn, id, phase, dat);
               Biome.SpawnListEntry chosen = list != null && !list.isEmpty() ? (Biome.SpawnListEntry)WeightedRandom.getRandomItem(worldServerIn.random, list) : null;
               return chosen;
            }
         } else {
            int phaseToUse = originsExist ? phase : 0;
            List<Biome.SpawnListEntry> list = SRPSpawning.getSpawns(worldServerIn, id, phaseToUse, dat);
            Biome.SpawnListEntry chosen = list != null && !list.isEmpty() ? (Biome.SpawnListEntry)WeightedRandom.getRandomItem(worldServerIn.random, list) : null;
            return chosen;
         }
      }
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

   private static String posToString(BlockPos pos) {
      return "(" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + ")";
   }
}
