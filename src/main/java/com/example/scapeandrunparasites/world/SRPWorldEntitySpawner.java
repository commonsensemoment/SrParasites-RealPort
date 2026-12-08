package com.example.scapeandrunparasites.world;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPSpawning;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.util.WeightedRandom;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.Heightmap;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.Event.Result;

public class SRPWorldEntitySpawner {
    private static final Set<ChunkPos> eligibleChunksForSpawning = Sets.newHashSet();

    public static int findChunksForSpawning(ServerWorld worldServerIn, boolean spawnHostileMobs, boolean spawnPeacefulMobs, boolean spawnOnSetTickRate) {
        if (!spawnHostileMobs && !spawnPeacefulMobs) {
            return 0;
        } else {
            eligibleChunksForSpawning.clear();

            for (PlayerEntity entityplayer : worldServerIn.players()) {
                if (!entityplayer.isSpectator()) {
                    int j = MathHelper.floor(entityplayer.getX() / 16.0D);
                    int k = MathHelper.floor(entityplayer.getZ() / 16.0D);

                    for (int i1 = -8; 8 >= i1; ++i1) {
                        for (int j1 = -8; 8 >= j1; ++j1) {
                            boolean flag = i1 == -8 || i1 == 8 || j1 == -8 || j1 == 8;
                            ChunkPos chunkpos = new ChunkPos(i1 + j, j1 + k);
                            if (!eligibleChunksForSpawning.contains(chunkpos)) {
                                if (!flag && worldServerIn.getWorldBorder().isWithinBounds(chunkpos)) {
                                    if (worldServerIn.hasChunk(chunkpos.x, chunkpos.z)) {
                                        eligibleChunksForSpawning.add(chunkpos);
                                    }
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
            BlockPos.Mutable blockpos$mutableblockpos = new BlockPos.Mutable();

            label113:
            for (ChunkPos chunkpos1 : shuffled) {
                BlockPos blockpos = getRandomChunkPosition(worldServerIn, chunkpos1.x, chunkpos1.z);
                int k1 = blockpos.getX();
                int l1 = blockpos.getY();
                int i2 = blockpos.getZ();
                BlockState iblockstate = worldServerIn.getBlockState(blockpos);
                if (!iblockstate.isRedstoneConductor(worldServerIn, blockpos)) {
                    int j2 = 0;

                    for (int k2 = 0; 3 > k2; ++k2) {
                        int l2 = k1;
                        int i3 = l1;
                        int j3 = i2;
                        MobSpawnInfo.Spawners biome$spawnlistentry = null;
                        ILivingEntityData ientitylivingdata = null;
                        int l3 = MathHelper.ceil(Math.random() * 4.0D);

                        for (int i4 = 0; l3 > i4; ++i4) {
                            l2 += worldServerIn.random.nextInt(6) - worldServerIn.random.nextInt(6);
                            i3 += worldServerIn.random.nextInt(1) - worldServerIn.random.nextInt(1);
                            j3 += worldServerIn.random.nextInt(6) - worldServerIn.random.nextInt(6);
                            blockpos$mutableblockpos.set(l2, i3, j3);
                            float f = (float) l2 + 0.5F;
                            float f1 = (float) j3 + 0.5F;
                            if (!worldServerIn.hasNearbyAlivePlayer((double) f, (double) i3, (double) f1, 24.0D) && blockpos1.distSqr((double) f, (double) i3, (double) f1, true) >= 576.0D) {
                                if (biome$spawnlistentry == null) {
                                    biome$spawnlistentry = getSpawnListEntryForTypeAt(worldServerIn, blockpos$mutableblockpos);
                                    if (biome$spawnlistentry == null) {
                                        break;
                                    }
                                }

                                if (canCreatureTypeSpawnAtLocation(EntitySpawnPlacementRegistry.getPlacementType(biome$spawnlistentry.type), worldServerIn, blockpos$mutableblockpos, biome$spawnlistentry.type)) {
                                    EntityParasiteBase entityliving;
                                    try {
                                        Entity created = biome$spawnlistentry.type.create(worldServerIn);
                                        if (!(created instanceof EntityParasiteBase)) {
                                            break;
                                        }
                                        entityliving = (EntityParasiteBase) created;
                                        entityliving.canSpawnSpawn = true;
                                    } catch (Exception var30) {
                                        return j4;
                                    }

                                    entityliving.moveTo((double) f, (double) i3, (double) f1, worldServerIn.random.nextFloat() * 360.0F, 0.0F);
                                    Event.Result canSpawn = ForgeEventFactory.canEntitySpawn(entityliving, worldServerIn, f, (float) i3, f1, null, SpawnReason.NATURAL);
                                    if (canSpawn == Result.ALLOW || canSpawn == Result.DEFAULT && entityliving.checkSpawnRules(worldServerIn, SpawnReason.NATURAL) && entityliving.checkSpawnObstruction(worldServerIn)) {
                                        if (!ForgeEventFactory.doSpecialSpawn(entityliving, worldServerIn, f, (float) i3, f1, null, SpawnReason.NATURAL)) {
                                            ientitylivingdata = entityliving.finalizeSpawn(worldServerIn, worldServerIn.getCurrentDifficultyAt(entityliving.blockPosition()), SpawnReason.NATURAL, ientitylivingdata, (CompoundNBT) null);
                                        }

                                        if (entityliving.checkSpawnObstruction(worldServerIn)) {
                                            ++j2;
                                            worldServerIn.addFreshEntity(entityliving);
                                        } else {
                                            entityliving.remove();
                                        }

                                        if (j2 >= ForgeEventFactory.getMaxSpawnPackSize(entityliving)) {
                                            continue label113;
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

    private static BlockPos getRandomChunkPosition(World worldIn, int x, int z) {
        Chunk chunk = worldIn.getChunk(x, z);
        int i = x * 16 + worldIn.random.nextInt(16);
        int j = z * 16 + worldIn.random.nextInt(16);
        int topY = chunk.getHeight(Heightmap.Type.WORLD_SURFACE, i & 15, j & 15);
        int k = MathHelper.roundUp(topY + 1, 16);
        int l = worldIn.random.nextInt(Math.max(1, k > 0 ? k : chunk.getHighestSectionPosition() + 16 - 1));
        return new BlockPos(i, l, j);
    }

    @Nullable
    public static MobSpawnInfo.Spawners getSpawnListEntryForTypeAt(ServerWorld worldServerIn, BlockPos pos) {
        List<MobSpawnInfo.Spawners> list = SRPSpawning.getSpawns(SRPSaveData.get(worldServerIn).getEvolutionPhase(SRPSaveData.getDimId(worldServerIn)));
        return list != null && !list.isEmpty() ? WeightedRandom.getRandomItem(new Random(), list) : null;
    }

    public static boolean canCreatureTypeSpawnAtLocation(EntitySpawnPlacementRegistry.PlacementType spawnPlacementTypeIn, World worldIn, BlockPos pos, @Nullable EntityType<?> entityType) {
        return !worldIn.getWorldBorder().isWithinBounds(pos) ? false : spawnPlacementTypeIn.canSpawnAt(worldIn, pos, entityType);
    }
}
