package com.example.scapeandrunparasites.util;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.block.*;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.SRPWorldData;
import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.network.SRPPacketBiomeChange;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteBall;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteBigBall;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteBush;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteColonyCore;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteMouth;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteNodeCore;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteSpine;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTallFlower;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTenFlower;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTree;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTreeThin;
import com.example.scapeandrunparasites.block.BlockInfestedBush;
import com.example.scapeandrunparasites.block.BlockParasiteSapling;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTreeAbstract;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.BiomeContainer;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunk;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.BreakableBlock;
import net.minecraft.block.BushBlock;
import net.minecraft.block.ContainerBlock;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.OreBlock;
import net.minecraft.block.TNTBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.IPlantable;
import net.minecraftforge.registries.ForgeRegistries;

public class ParasiteEventWorld {
    public static int blockInfestedCount;
    public static int blockParasiteCount;

    public static int getTimer(int meta) {
        int timer = 40;
        if (meta == 1) {
            timer = 20 * SRPConfigMobs.venkrolBlockTime;
        } else if (meta == 2) {
            timer = 20 * SRPConfigMobs.venkrolsiiBlockTime;
        } else if (meta == 3) {
            timer = 20 * SRPConfigMobs.venkrolsiiiBlockTime;
        }
        return timer;
    }

    private static boolean blockException(World worldIn, BlockPos pos, Block block, BlockState state, String[] list, boolean invert, float maxHardness) {
        float bHard = state.getDestroySpeed(worldIn, pos);
        if (block instanceof BreakableBlock && state.getMaterial() == Material.ICE) {
            return false;
        }
        if (bHard > maxHardness || 0.0F > bHard) {
            return true;
        }
        ResourceLocation regName = block.getRegistryName();
        if (regName != null && ParasiteEventEntity.checkName(regName.toString(), list, invert)) {
            return true;
        }
        return block instanceof BreakableBlock
                || block instanceof ContainerBlock
                || block instanceof OreBlock
                || block instanceof HorizontalBlock
                || block instanceof TNTBlock
                || block instanceof IPlantable
                || !state.getMaterial().isSolid();
    }

    public static int canBiomeStillExist(World worldIn, BlockPos pos, boolean spread) {
        return SRPConfigWorld.nodesActivated && SRPConfigWorld.biomeRegster
                ? SRPWorldData.get(worldIn).nearestHeartAge(pos, spread, 0)
                : -1;
    }

    private static Field biomesArrayField;

    private static void setChunkBiomeAt(World worldIn, BlockPos pos, Biome targetBiome) {
        if (worldIn == null || targetBiome == null) return;
        IChunk ichunk = worldIn.getChunk(pos);
        if (!(ichunk instanceof Chunk)) return;
        BiomeContainer container = ((Chunk) ichunk).getBiomes();
        if (container == null) return;

        try {
            if (biomesArrayField == null) {
                try {
                    biomesArrayField = ObfuscationReflectionHelper.findField(BiomeContainer.class, "field_227054_f_");
                } catch (Throwable t) {
                    for (Field f : BiomeContainer.class.getDeclaredFields()) {
                        if (Biome[].class.isAssignableFrom(f.getType())) {
                            f.setAccessible(true);
                            biomesArrayField = f;
                            break;
                        }
                    }
                }
            }
            if (biomesArrayField != null) {
                Biome[] biomes = (Biome[]) biomesArrayField.get(container);
                if (biomes != null) {
                    int idx = ((pos.getY() >> 2) & 63) << 4 | ((pos.getZ() >> 2) & 3) << 2 | ((pos.getX() >> 2) & 3);
                    if (idx >= 0 && biomes.length > idx) {
                        biomes[idx] = targetBiome;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static void SpreadBiome(World worldIn, BlockPos pos, int age) {
        if (!SRPConfigWorld.nodesActivated || !SRPConfigWorld.biomeRegster) return;
        SRPWorldData data = SRPWorldData.get(worldIn);
        int distance = data.getDistanceSpreadByAge(age, false);

        for (int x = pos.getX() - 4; pos.getX() + 4 >= x; ++x) {
            for (int z = pos.getZ() - 4; pos.getZ() + 4 >= z; ++z) {
                BlockPos convert = new BlockPos(x, pos.getY(), z);
                ResourceLocation biomeName = worldIn.getBiome(convert).getRegistryName();
                if (data.isInRangeOfHeart(convert, (double) distance) != -1
                        && (biomeName == null || !ParasiteEventEntity.checkName(biomeName.toString(), SRPConfigWorld.biomeBlackList, SRPConfigWorld.biomeBlackListInverted))) {
                    positionToParasiteBiome(worldIn, convert);
                    if (!worldIn.isClientSide) {
                        SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketBiomeChange(convert, true));
                    }
                }
            }
        }
    }


    /*public static void positionToParasiteBiome(World worldIn, BlockPos pos) {
        Biome parasiteBiome = SRPBiomes.BIOME_PARASITE.get();
        for (int y = 0; 256 > y; y += 4) {
            setChunkBiomeAt(worldIn, new BlockPos(pos.getX(), y, pos.getZ()), parasiteBiome);
        }
    }*/
    public static void positionToParasiteBiome(World worldIn, BlockPos pos) {
        Biome parasiteBiome = worldIn.registryAccess()
                .registryOrThrow(Registry.BIOME_REGISTRY)
                .get(SRPBiomes.BIOME_PARASITE_KEY);
        if (parasiteBiome != null) {
            for (int y = 0; 256 > y; y += 4) {
                setChunkBiomeAt(worldIn, new BlockPos(pos.getX(), y, pos.getZ()), parasiteBiome);
            }
        }
    }

    /*public static void killBiome(World worldIn, BlockPos pos, int range) {
        for (int x = pos.getX() - range; pos.getX() + range >= x; ++x) {
            for (int z = pos.getZ() - range; pos.getZ() + range >= z; ++z) {
                BlockPos convert = new BlockPos(x, pos.getY(), z);
                if (worldIn.getBiome(convert) == SRPBiomes.BIOME_PARASITE.get()) {
                    positionToBiome(worldIn, convert);
                    if (!worldIn.isClientSide) {
                        SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketBiomeChange(convert, false));
                    }
                }
            }
        }
    }*/
    public static void killBiome(World worldIn, BlockPos pos, int range) {
        Biome parasiteBiome = worldIn.registryAccess()
                .registryOrThrow(Registry.BIOME_REGISTRY)
                .get(SRPBiomes.BIOME_PARASITE_KEY);
        if (parasiteBiome == null) return;

        for (int x = pos.getX() - range; pos.getX() + range >= x; ++x) {
            for (int z = pos.getZ() - range; pos.getZ() + range >= z; ++z) {
                BlockPos convert = new BlockPos(x, pos.getY(), z);
                if (worldIn.getBiome(convert) == parasiteBiome) {
                    positionToBiome(worldIn, convert);
                    if (!worldIn.isClientSide) {
                        SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketBiomeChange(convert, false));
                    }
                }
            }
        }
    }

    public static void positionToBiome(World worldIn, BlockPos pos) {
        Biome plains = worldIn.registryAccess().registryOrThrow(Registry.BIOME_REGISTRY).get(Biomes.PLAINS);
        if (plains != null) {
            for (int y = 0; 256 > y; y += 4) {
                setChunkBiomeAt(worldIn, new BlockPos(pos.getX(), y, pos.getZ()), plains);
            }
        }
    }

    public static int placeHeartInWorld(World worldIn, BlockPos pos) {
        if (!SRPConfigWorld.nodesActivated) return 3;
        if (!SRPConfigWorld.biomeRegster) return 4;
        if (!checkBlackListNodes(worldIn)) return 2;

        BlockPos origin = (worldIn instanceof ServerWorld) ? ((ServerWorld) worldIn).getSharedSpawnPos() : BlockPos.ZERO;
        double minDistSq = (double) (SRPConfigWorld.minimumDistanceFromSpawnPoint * SRPConfigWorld.minimumDistanceFromSpawnPoint);
        if (minDistSq > getDistanceSQ(origin.getX(), origin.getY(), origin.getZ(), pos.getX(), pos.getY(), pos.getZ())) {
            return 5;
        }

        SRPWorldData data = SRPWorldData.get(worldIn);
        if (SRPConfigSystems.useEvolution) {
            if (SRPConfigSystems.evolutionNodeUnlock > SRPSaveData.get(worldIn).getEvolutionPhase(SRPSaveData.getDimId(worldIn))) {
                return 6;
            }
        } else if (!SRPConfigWorld.venkrolNode) {
            return 10;
        }

        pos = ParasiteEventEntity.getFloor(worldIn, pos, 100);
        if (pos == null) return 7;

        int key = data.setNode(pos.getX(), pos.getY(), pos.getZ());
        if (key == 1) {
            new WorldGenParasiteNodeCore(false, 1).generate(worldIn, worldIn.random, pos);
            worldIn.setBlock(pos, SRPBlocks.BiomeHeart.get().defaultBlockState(), 3);
            SpreadBiome(worldIn, pos, 1);
            ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigWorld.nodeWarning, 100);
            return 1;
        }
        return key;
    }

    public static double getDistanceSQ(double rootx, double rooty, double rootz, double standingx, double standingy, double standingz) {
        double d0 = rootx - standingx;
        double d1 = rooty - standingy;
        double d2 = rootz - standingz;
        return d0 * d0 + d1 * d1 + d2 * d2;
    }

    private static boolean checkBlackListNodes(World worldIn) {
        int dim = SRPSaveData.getDimId(worldIn);
        for (int i : SRPConfigWorld.blackListedDimensionsNodes) {
            if (i == dim) return true;
        }
        return false;
    }

    public static boolean removeHeartInWorld(World worldIn, BlockPos pos) {
        if (SRPConfigWorld.nodesActivated && SRPConfigWorld.biomeRegster) {
            return SRPWorldData.get(worldIn).removeNode(pos.getX(), pos.getY(), pos.getZ());
        }
        return false;
    }

    public static int getHeartAgePostion(World worldIn, BlockPos pos) {
        return SRPWorldData.get(worldIn).getHeartPocition(pos, 0);
    }

    public static int nodesPoints(World worldIn) {
        return SRPWorldData.get(worldIn).totalNodePoints(0);
    }

    public static void canInfestBlock(World worldIn, BlockPos pos, Random rand, int stage, boolean fromVenkrol) {
        if (blockInfestedCount > SRPConfig.BlockInfestedLimit) return;
        if (worldIn.getDifficulty() == Difficulty.PEACEFUL) return;

        int convertedBlocks = 0;
        int pivot = 0;
        int range = SRPConfigMobs.venkrolsiiiRange - 1;
        int rangeY = SRPConfigMobs.venkrolsiiiRangeY;

        if (fromVenkrol) {
            AxisAlignedBB box = new AxisAlignedBB(pos).inflate(range, rangeY, range);
            List<Entity> architects = worldIn.getEntities((Entity) null, box, e -> {
                ResourceLocation id = e.getType().getRegistryName();
                return id != null && SRPMain.MOD_ID.equals(id.getNamespace())
                        && (id.getPath().startsWith("beckon") || id.getPath().startsWith("dispatcher"));
            });

            if (architects.isEmpty() && 4 > stage) {
                BlockState aboveState = worldIn.getBlockState(pos.above());
                if (SRPConfigSystems.rsVenkrolEmpty > worldIn.random.nextDouble() && stage != 1
                        && (aboveState.isAir() || aboveState.getBlock() instanceof BushBlock)) {
                    if (worldIn.getMaxLocalRawBrightness(pos.above()) > 7) return;
                    if (worldIn.getBrightness(LightType.BLOCK, pos.above()) > 7) return;

                    if (worldIn instanceof ServerWorld) {
                        EntityType<?> beckonType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(SRPMain.MOD_ID, "beckon_si"));
                        if (beckonType != null) {
                            beckonType.spawn((ServerWorld) worldIn, null, null, pos.above(), SpawnReason.NATURAL, false, false);
                        }
                    }
                }
                return;
            }
        }

        for (int dir = 0; dir <= 5; ++dir) {
            BlockPos helper = directionToSpread(pos, dir);
            BlockState lookingState = worldIn.getBlockState(helper);
            Material mat = lookingState.getMaterial();
            Block lookingBlock = lookingState.getBlock();

            if (lookingBlock.is(BlockTags.LOGS) && stage <= 3) {
                ++convertedBlocks;
                worldIn.setBlock(helper, SRPBlocks.InfestedTrunk.get().defaultBlockState(), 3);
            }

            if (!blockException(worldIn, helper, lookingBlock, lookingState, SRPConfigSystems.blockBList, SRPConfigSystems.blockBListWhite, SRPConfigSystems.rsBlockIMaxH) || stage > 3) {
                if (lookingBlock instanceof BlockBase) {
                    if (lookingBlock != SRPBlocks.BiomeHeart.get() && lookingBlock != SRPBlocks.ColonyHeart.get()) {
                        if (lookingBlock == SRPBlocks.InfestedStain.get()) {
                            int lookM = lookingState.getValue(BlockInfestedStain.STAGE);
                            if (4 > stage) {
                                if (stage > lookM) {
                                    worldIn.setBlock(helper, SRPBlocks.InfestedStain.get().defaultBlockState().setValue(BlockInfestedStain.STAGE, stage), 3);
                                }
                            } else if (1 >= lookM || stage == 5) {
                                worldIn.setBlock(helper, SRPBlocks.InfestedStain.get().defaultBlockState().setValue(BlockInfestedStain.STAGE, stage), 3);
                            }
                        } else if (lookingBlock == SRPBlocks.InfestedRubble.get()) {
                            int lookM = lookingState.getValue(BlockInfestedRubble.STAGE);
                            if (4 > stage) {
                                if (stage > lookM && stage >= 2) {
                                    worldIn.setBlock(helper, SRPBlocks.InfestedRubble.get().defaultBlockState().setValue(BlockInfestedRubble.STAGE, stage), 3);
                                }
                            } else if (1 >= lookM || stage == 5) {
                                worldIn.setBlock(helper, SRPBlocks.InfestedRubble.get().defaultBlockState().setValue(BlockInfestedRubble.STAGE, stage), 3);
                            }
                        }
                    }
                } else if (4 > stage) {
                    if (mat == Material.DIRT || mat == Material.GRASS || mat == Material.SAND) {
                        worldIn.setBlock(helper, SRPBlocks.InfestedStain.get().defaultBlockState().setValue(BlockInfestedStain.STAGE, stage), 3);
                        ++convertedBlocks;
                        spawnGenFeatureInfested(worldIn, helper.above(), rand);
                        spawnGenRoofInfested(worldIn, helper.below(), rand);
                    } else if (mat == Material.STONE && stage >= 2) {
                        worldIn.setBlock(helper, SRPBlocks.InfestedRubble.get().defaultBlockState().setValue(BlockInfestedRubble.STAGE, stage), 3);
                        ++convertedBlocks;
                        spawnGenFeatureInfested(worldIn, helper.above(), rand);
                        spawnGenRoofInfested(worldIn, helper.below(), rand);
                    }
                }
            }
        }
        if (stage >= 4) {
            Block currentBlock = worldIn.getBlockState(pos).getBlock();
            if (currentBlock == SRPBlocks.InfestedStain.get() && SRPBlocks.optionalDirt != null) {
                worldIn.setBlock(pos, SRPBlocks.optionalDirt.defaultBlockState(), 3);
            } else if (currentBlock == SRPBlocks.InfestedRubble.get() && SRPBlocks.optionalRub != null) {
                worldIn.setBlock(pos, SRPBlocks.optionalRub.defaultBlockState(), 3);
            }
            BlockState aboveState = worldIn.getBlockState(pos.above());
            if (aboveState.isAir() || aboveState.getBlock() == SRPBlocks.ParasiteBush.get()) {
                worldIn.setBlock(pos.above(), SRPBlocks.InfestRemain.get().defaultBlockState(), 3);
            }
        } else if (convertedBlocks != 0) {
            blockInfestedCount += convertedBlocks;
            if (SRPConfigSystems.useEvolution) {
                int points = pivot != 0
                        ? SRPConfigSystems.valueBlock * convertedBlocks * SRPConfigSystems.pivotPointMultiplier * pivot
                        : SRPConfigSystems.valueBlock * convertedBlocks;
                SRPSaveData.get(worldIn).setTotalKills(SRPSaveData.getDimId(worldIn), points, true, worldIn, true);
            }
        }
    }
    public static void spreadBiomeBlockStain(World worldIn, BlockPos pos, Random rand) {
        int convertedBlocks = 0;
        for (int dir = 0; dir <= 5; ++dir) {
            BlockPos helper = directionToSpread(pos, dir);
            BlockState lookingState = worldIn.getBlockState(helper);
            Material mat = lookingState.getMaterial();
            Block lookingBlock = lookingState.getBlock();
            if (lookingBlock.is(BlockTags.LOGS) || lookingBlock == SRPBlocks.InfestedTrunk.get()) {
                ++convertedBlocks;
                worldIn.setBlock(helper, SRPBlocks.ParasiteTrunk.get().defaultBlockState(), 3);
            }
            if (!blockException(worldIn, helper, lookingBlock, lookingState, SRPConfigWorld.blockBBiomeList, SRPConfigWorld.blockBBiomeListWhite, SRPConfigWorld.biomeBlockIMaxH)) {
                if (lookingBlock == SRPBlocks.InfestedStain.get() || mat == Material.DIRT || mat == Material.GRASS) {
                    worldIn.setBlock(helper, SRPBlocks.ParasiteStain.get().defaultBlockState(), 3);
                    ++convertedBlocks;
                    spawnGenFeatureParasite(worldIn, helper.above(), rand);
                    spawnGenRoofParasite(worldIn, helper.below(), rand);
                } else if (mat == Material.SAND) {
                    worldIn.setBlock(helper, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.MUD), 3);
                    ++convertedBlocks;
                    spawnGenFeatureParasite(worldIn, helper.above(), rand);
                    spawnGenRoofParasite(worldIn, helper.below(), rand);
                } else if (mat == Material.STONE) {
                    if (lookingBlock != SRPBlocks.BiomeHeart.get() && lookingBlock != SRPBlocks.ColonyHeart.get()) {
                        ResourceLocation regName = lookingBlock.getRegistryName();
                        if (lookingBlock == Blocks.OBSIDIAN) {
                            worldIn.setBlock(helper, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.OBSIDIAN), 3);
                        } else if (regName != null && regName.toString().contains("brick")) {
                            worldIn.setBlock(helper, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.BRICKS), 3);
                        } else {
                            worldIn.setBlock(helper, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.STONE), 3);
                        }
                        ++convertedBlocks;
                        spawnGenFeatureParasite(worldIn, helper.above(), rand);
                        spawnGenRoofParasite(worldIn, helper.below(), rand);
                    }
                } else if (mat == Material.SPONGE) {
                    worldIn.setBlock(helper, SRPBlocks.ParasiteStain.get().defaultBlockState().setValue(BlockParasiteStain.VARIANT, BlockParasiteStain.EnumType.FLESH), 3);
                    ++convertedBlocks;
                } else if (mat == Material.ICE || mat == Material.ICE_SOLID) {
                    worldIn.setBlock(helper, SRPBlocks.BloodyIce.get().defaultBlockState(), 3);
                    ++convertedBlocks;
                } else if (mat == Material.METAL) {
                    worldIn.setBlock(helper, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.METAL), 3);
                    ++convertedBlocks;
                } else if (mat == Material.WOOD && !lookingBlock.is(BlockTags.LOGS) && lookingBlock != SRPBlocks.InfestedTrunk.get()) {
                    ResourceLocation regName = lookingBlock.getRegistryName();
                    if (regName != null && regName.toString().contains("mushroom")) {
                        worldIn.setBlock(helper, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.FUNGUS), 3);
                    } else {
                        worldIn.setBlock(helper, SRPBlocks.ParasiteRubble.get().defaultBlockState().setValue(BlockParasiteRubble.VARIANT, BlockParasiteRubble.EnumType.WOOD), 3);
                    }
                    ++convertedBlocks;
                }
            }
        }
        if (convertedBlocks != 0) {
            blockParasiteCount += convertedBlocks;
            if (SRPConfigSystems.useEvolution) {
                SRPSaveData.get(worldIn).setTotalKills(SRPSaveData.getDimId(worldIn), SRPConfigSystems.valueBlock * convertedBlocks, true, worldIn, true);
            }
        }
    }
    public static void spreadBiomeBlockTrunk(World worldIn, BlockPos pos, Random rand) {
        for (int x = -1; x <= 1; ++x) {
            for (int z = -1; z <= 1; ++z) {
                for (int y = -1; y <= 1; ++y) {
                    BlockPos helper = pos.offset(x, y, z);
                    Block lookingBlock = worldIn.getBlockState(helper).getBlock();
                    if (lookingBlock.is(BlockTags.LOGS) && lookingBlock != SRPBlocks.ParasiteTrunk.get()) {
                        worldIn.setBlock(helper, SRPBlocks.ParasiteTrunk.get().defaultBlockState(), 3);
                        if (SRPConfigSystems.useEvolution) {
                            SRPSaveData.get(worldIn).setTotalKills(SRPSaveData.getDimId(worldIn), SRPConfigSystems.valueBlock, true, worldIn, true);
                        }
                    }
                }
            }
        }
    }
    public static BlockPos directionToSpread(BlockPos atm, int choice) {
        switch (choice) {
            case 0: return atm.north();
            case 1: return atm.east();
            case 2: return atm.west();
            case 3: return atm.south();
            case 4: return atm.above();
            default: return atm.below();
        }
    }
    public static void spawnGenFeatureParasite(World worldIn, BlockPos pos, Random rand) {
        double bonus = 0.0D;
        BlockState stateAt = worldIn.getBlockState(pos);
        if (!stateAt.isAir() && stateAt.getMaterial() == Material.WATER) {
            pos = ParasiteEventEntity.getFloor(worldIn, pos, 10);
            bonus = 3.0E-5D;
            if (pos == null) {
                return;
            }
        }

        if (SRPConfigWorld.biomeTree > rand.nextDouble()) {
            if (0.2D > rand.nextDouble()) {
                WorldGenParasiteTreeAbstract gen = new WorldGenParasiteTreeThin(false);
                if (!gen.generate(worldIn, rand, pos) && worldIn.getBlockState(pos).isAir()) {
                    worldIn.setBlock(pos, SRPBlocks.ParasiteSapling.get().defaultBlockState().setValue(BlockParasiteSapling.VARIANT, BlockParasiteSapling.EnumType.TREE), 3);
                }
            } else {
                WorldGenParasiteTreeAbstract gen = new WorldGenParasiteTree(false);
                if (!gen.generate(worldIn, rand, pos) && worldIn.getBlockState(pos).isAir()) {
                    worldIn.setBlock(pos, SRPBlocks.ParasiteSapling.get().defaultBlockState().setValue(BlockParasiteSapling.VARIANT, BlockParasiteSapling.EnumType.TREETHIN), 3);
                }
            }
        } else if (SRPConfigWorld.biomeFlower > rand.nextDouble()) {
            WorldGenParasiteTallFlower gen = new WorldGenParasiteTallFlower(false);
            if (!gen.generate(worldIn, rand, pos) && worldIn.getBlockState(pos).isAir()) {
                worldIn.setBlock(pos, SRPBlocks.ParasiteSapling.get().defaultBlockState().setValue(BlockParasiteSapling.VARIANT, BlockParasiteSapling.EnumType.FLOWERTALL), 3);
            }
        } else if (SRPConfigWorld.biomeSpine > rand.nextDouble()) {
            new WorldGenParasiteSpine(false).generate(worldIn, rand, pos);
        } else if (SRPConfigWorld.biomeTenflower > rand.nextDouble()) {
            new WorldGenParasiteTenFlower(false).generate(worldIn, rand, pos);
        } else if (SRPConfigWorld.biomeBall + bonus > rand.nextDouble()) {
            new WorldGenParasiteBall(false).generate(worldIn, rand, pos);
        } else if (SRPConfigWorld.biomeBigBall + bonus > rand.nextDouble()) {
            new WorldGenParasiteBigBall(false).generate(worldIn, rand, pos);
        } else {
            if (rand.nextInt(500) == 0) {
                new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.TENDRIL, 4).generate(worldIn, rand, pos);
            }

            if (rand.nextInt(250) == 0) {
                switch (rand.nextInt(3)) {
                    case 0:
                        new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.POP, 1).generate(worldIn, rand, pos);
                        break;
                    case 1:
                        new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.EYE, 2).generate(worldIn, rand, pos);
                        break;
                    case 2:
                        new WorldGenParasiteBush(false, BlockParasiteBush.EnumType.TOOH, 3).generate(worldIn, rand, pos);
                        break;
                }
            }

            if (SRPConfigWorld.biomeMouth > rand.nextDouble()) {
                new WorldGenParasiteMouth(false).generate(worldIn, rand, pos);
            }
        }
    }

    public static void spawnGenRoofParasite(World worldIn, BlockPos pos, Random rand) {
        if (worldIn.getBlockState(pos).isAir()) {
            worldIn.setBlock(pos, SRPBlocks.ParasiteBush.get().defaultBlockState().setValue(BlockParasiteBush.VARIANT, BlockParasiteBush.EnumType.BINE), 3);
            pos = pos.below();
            if (worldIn.getBlockState(pos).isAir()) {
                worldIn.setBlock(pos, SRPBlocks.ParasiteBush.get().defaultBlockState().setValue(BlockParasiteBush.VARIANT, BlockParasiteBush.EnumType.BINE), 3);
                pos = pos.below();
                if (rand.nextInt(2) == 0 && worldIn.getBlockState(pos).isAir()) {
                    worldIn.setBlock(pos, SRPBlocks.ParasiteBush.get().defaultBlockState().setValue(BlockParasiteBush.VARIANT, BlockParasiteBush.EnumType.BINE), 3);
                    pos = pos.below();
                    if (rand.nextInt(2) == 0 && worldIn.getBlockState(pos).isAir()) {
                        worldIn.setBlock(pos, SRPBlocks.ParasiteBush.get().defaultBlockState().setValue(BlockParasiteBush.VARIANT, BlockParasiteBush.EnumType.BINE), 3);
                        pos = pos.below();
                        if (rand.nextInt(2) == 0 && worldIn.getBlockState(pos).isAir()) {
                            worldIn.setBlock(pos, SRPBlocks.ParasiteBush.get().defaultBlockState().setValue(BlockParasiteBush.VARIANT, BlockParasiteBush.EnumType.BINE), 3);
                        }
                    }
                }
            }
        }
    }

    public static void spawnGenFeatureInfested(World worldIn, BlockPos pos, Random rand) {
        BlockState stateAt = worldIn.getBlockState(pos);
        if (!stateAt.isAir() && stateAt.getMaterial() == Material.WATER) {
            pos = ParasiteEventEntity.getFloor(worldIn, pos, 10);
            if (pos == null) {
                return;
            }
        }

        if (rand.nextInt(20) == 0) {
            new WorldGenParasiteBush(false, BlockInfestedBush.EnumType.SPINE, 4).generate(worldIn, rand, pos);
        }

        if (rand.nextInt(20) == 0) {
            if (rand.nextInt(2) == 0) {
                new WorldGenParasiteBush(false, BlockInfestedBush.EnumType.ARC, 2).generate(worldIn, rand, pos);
            } else {
                new WorldGenParasiteBush(false, BlockInfestedBush.EnumType.GRASS1, 1).generate(worldIn, rand, pos);
            }
        }
    }

    public static void spawnGenRoofInfested(World worldIn, BlockPos pos, Random rand) {
        if (worldIn.getBlockState(pos).isAir() && rand.nextInt(5) == 0) {
            worldIn.setBlock(pos, SRPBlocks.InfestedBush.get().defaultBlockState().setValue(BlockInfestedBush.VARIANT, BlockInfestedBush.EnumType.VINE), 3);
            pos = pos.below();
            if (rand.nextInt(4) == 0 && worldIn.getBlockState(pos).isAir()) {
                worldIn.setBlock(pos, SRPBlocks.InfestedBush.get().defaultBlockState().setValue(BlockInfestedBush.VARIANT, BlockInfestedBush.EnumType.VINE), 3);
                pos = pos.below();
                if (rand.nextInt(3) == 0 && worldIn.getBlockState(pos).isAir()) {
                    worldIn.setBlock(pos, SRPBlocks.InfestedBush.get().defaultBlockState().setValue(BlockInfestedBush.VARIANT, BlockInfestedBush.EnumType.VINE), 3);
                }
            }
        }
    }

    public static void checkNodeStatus(World worldIn) {
        SRPWorldData.get(worldIn).checkHeartExistance(worldIn);
    }
    public static int placeColonyInWorld(World worldIn, BlockPos pos) {
        if (!SRPConfigWorld.coloniesActivated) return 3;
        if (!checkBlackListColonies(worldIn)) return 2;
        SRPWorldData data = SRPWorldData.get(worldIn);
        if (SRPConfigSystems.useEvolution) {
            if (SRPConfigSystems.evolutionColonyUnlock > SRPSaveData.get(worldIn).getEvolutionPhase(SRPSaveData.getDimId(worldIn))) {
                return 4;
            }
        } else if (!SRPConfigWorld.dodColony) {
            return 6;
        }
        int newX = findNumberMultipleOf(pos.getX(), 26);
        int newZ = findNumberMultipleOf(pos.getZ(), 26);
        BlockPos newPos = ParasiteEventEntity.getFloor(worldIn, new BlockPos(newX, pos.getY(), newZ), 100);
        if (newPos == null) return 5;
        int key = data.setColony(newPos.getX(), newPos.getY(), newPos.getZ());
        if (key == 1) {
            new WorldGenParasiteColonyCore(false).generate(worldIn, worldIn.random, newPos);
            worldIn.setBlock(newPos, SRPBlocks.ColonyHeart.get().defaultBlockState(), 3);
            ParasiteEventEntity.alertAllPlayerDim(worldIn, SRPConfigWorld.colonyWarning, 101);
            return 1;
        }
        return key;
    }
    private static boolean checkBlackListColonies(World worldIn) {
        int dim = SRPSaveData.getDimId(worldIn);
        for (int i : SRPConfigWorld.blackListedDimensionsColonies) {
            if (i == dim) return true;
        }
        return false;
    }
    private static int findNumberMultipleOf(int n, int x) {
        boolean neg = false;
        if (0 > n) {
            n *= -1;
            neg = true;
        }
        n += x / 2;
        n -= n % x;
        if (neg) {
            n *= -1;
        }
        return n;
    }
    public static boolean removeColonyInWorld(World worldIn, BlockPos pos) {
        if (!SRPConfigWorld.coloniesActivated) return false;
        SRPWorldData data = SRPWorldData.get(worldIn);
        if (data.removeColony(pos.getX(), pos.getY(), pos.getZ())) {
            data.resetGlobalAdaptation();
            return true;
        }
        return false;
    }
    public static BlockPos rangeOfColony(World worldIn, BlockPos pos, boolean effect) {
        return SRPWorldData.get(worldIn).nearestColonyPosition(pos, effect);
    }
    public static int numberofColonies(World worldIn) {
        return SRPWorldData.get(worldIn).colonunumber();
    }
    public static int spreadOfColony(World worldIn, BlockPos pos) {
        return SRPWorldData.get(worldIn).getColonyDistanceSpreadByPosition(pos, false);
    }
    public static void checkColonyStatus(World worldIn) {
        SRPWorldData.get(worldIn).checkColonyExistance(worldIn);
    }
}