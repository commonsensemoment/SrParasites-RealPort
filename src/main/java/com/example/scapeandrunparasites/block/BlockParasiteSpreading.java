package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPReference;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.util.convert.BeckonBlockInfestation;
import com.example.scapeandrunparasites.util.handlers.BiomeUpdateQueue;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.SRPWorldData;
import com.example.scapeandrunparasites.world.biome.BiomeParasiteBase;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public class BlockParasiteSpreading extends BlockBase {
   public static int blockParasiteCount;
   public boolean isInfestedBlock;

   public BlockParasiteSpreading(Material material, String name, float hardness, boolean creative, boolean isInfested) {
      super(material, name, hardness, creative, true);
      this.isInfestedBlock = isInfested;
   }

   public BlockParasiteSpreading(Material material, String name, float hardness, boolean creative, boolean isInfested, float resistance) {
      this(material, name, hardness, creative, isInfested);
      this.friction(resistance);
   }

   public void tick(World worldIn, BlockPos pos, BlockState state, Random rand) {
      if (worldIn.isAreaLoaded(pos, 3)) {
         BlockState aboveState = worldIn.getBlockState(pos.above());
         Block aboveBlock = aboveState.getBlock();
         boolean hasSnowAbove = aboveBlock == Blocks.SNOW || aboveBlock == Blocks.SNOW_BLOCK;
         if (this == SRPBlocks.HarlequinnGrass.get()) {
            if (hasSnowAbove) {
               worldIn.setBlock(pos, SRPBlocks.LocsBlock.get().defaultBlockState(), 3);
               return;
            }
         } else if (this == SRPBlocks.HarleskinnBlock.get() && aboveBlock == SRPBlocks.LocsBlock.get()) {
            worldIn.setBlock(pos, SRPBlocks.HarlequinnGrass.get().defaultBlockState(), 3);
            return;
         }

         if (!this.isInfestedBlock) {
            this.randomTick(worldIn, pos, state, rand);
         } else if (rand.nextDouble() < (double)0.5F) {
            if (worldIn.getBiome(pos) instanceof BiomeParasiteBase) {
               BiomeParasiteBase biomePara = (BiomeParasiteBase)worldIn.getBiome(pos);
               String[] blockList = biomePara.getDirt().split(":");
               Block one = Block.byName(blockList[0] + ":" + blockList[1]);
               worldIn.setBlock(pos, one.func_176203_a(Integer.parseInt(blockList[2])));
            } else {
               int heart = ParasiteEventWorld.canBiomeStillExist(worldIn, pos, true);
               if (heart > 0) {
                  SpreadBiome(worldIn, pos, heart, ParasiteEventWorld.canBiomeStillExistType(worldIn, pos, true));
               }
            }
         } else if (rand.nextDouble() <= 0.05) {
            this.randomTick(worldIn, pos, state, rand);
         }

      }
   }

   public void randomTick(World worldIn, BlockPos pos, BlockState state, Random rand) {
      if (!worldIn.isClientSide) {
         if (this.isInfestedBlock) {
            canInfestBlock(worldIn, pos, rand, this.getValue(state), true);
         } else if (worldIn.getBiome(pos) instanceof BiomeParasiteBase) {
            spreadBiomeBlockStain(worldIn, pos, rand);
         } else {
            int heart = ParasiteEventWorld.canBiomeStillExist(worldIn, pos, true);
            if (heart > 0) {
               SpreadBiome(worldIn, pos, heart, ParasiteEventWorld.canBiomeStillExistType(worldIn, pos, true));
            }
         }
      }

   }

   public void stepOn(World worldIn, BlockPos pos, Entity entityIn) {
   }

   public boolean removedByPlayer(BlockState state, World world, BlockPos pos, PlayerEntity player, boolean willHarvest) {
      boolean flag = super.removedByPlayer(state, world, pos, player, willHarvest);
      if (world.isClientSide) {
         return flag;
      } else {
         if (SRPConfigSystems.useEvolution && this.getValue(state) > 0) {
            SRPSaveData data = SRPSaveData.get(world);
            data.setTotalKills(SRPSaveData.getDimId(world), -SRPConfigSystems.valueLossBlockStain, true, world, false, 19);
         }

         return flag;
      }
   }

   public static void SpreadBiome(World worldIn, BlockPos pos, int age, int type) {
      if (SRPConfigWorld.nodesActivated && SRPConfigWorld.biomeRegster) {
         SRPWorldData data = SRPWorldData.get(worldIn);
         int distance = data.getDistanceSpreadByAge(age, false);

         for(int x = pos.getX() - 4; x <= pos.getX() + 4; ++x) {
            for(int z = pos.getZ() - 4; z <= pos.getZ() + 4; ++z) {
               BlockPos convert = new BlockPos(x, pos.getY(), z);
               if (data.isInRangeOfHeart(convert, (double)distance) != -1 && !ParasiteEventEntity.checkName(worldIn.getBiome(convert).getRegistryName().toString(), SRPConfigWorld.biomeBlackList, SRPConfigWorld.biomeBlackListInverted)) {
                  Biome current = worldIn.getBiome(convert);
                  if (!(current instanceof BiomeParasiteBase)) {
                     Biome target = SRPReference.getBiomeFromInt(type);
                     if (target == null || current != target) {
                        positionToParasiteBiome(worldIn, convert, type);
                        BiomeUpdateQueue.enqueue(convert.getX(), convert.getY(), convert.getZ(), true, type, SRPSaveData.getDimId(worldIn));
                     }
                  }
               }
            }
         }

      }
   }

   public static void spreadBiomeBlockStain(World worldIn, BlockPos pos, Random rand) {
      if (worldIn.getBiome(pos) instanceof BiomeParasiteBase) {
         BiomeParasiteBase biomePara = (BiomeParasiteBase)worldIn.getBiome(pos);
         int covertedBlocks = 0;

         for(int dir = 0; dir <= 5; ++dir) {
            BlockPos helper = directionToSpread(pos, dir);
            covertedBlocks += biomePara.convertBlock(helper, worldIn, rand);
            spreadToAir(worldIn, helper);
            blockParasiteCount += covertedBlocks;
         }

         if (covertedBlocks != 0 && SRPConfigSystems.useEvolution) {
            SRPSaveData.get(worldIn).setTotalKills(SRPSaveData.getDimId(worldIn), SRPConfigSystems.valueBlock * covertedBlocks, true, worldIn, true, 20);
         }

      }
   }

   public static void spreadBiomeBlockTrunk(World worldIn, BlockPos pos, Random rand) {
      if (worldIn.getDifficulty() != Difficulty.PEACEFUL) {
         int posx = pos.getX();
         int posz = pos.getZ();
         int posy = pos.getY();

         for(int x = -1; x <= 1; ++x) {
            for(int z = -1; z <= 1; ++z) {
               for(int y = -1; y <= 1; ++y) {
                  BlockPos helper = new BlockPos(posx + x, posy + y, posz + z);
                  BlockState lookingState = worldIn.getBlockState(helper);
                  Block lookingBlock = lookingState.getBlock();
                  if (lookingBlock.isWood(worldIn, helper) && lookingBlock != SRPBlocks.ParasiteTrunk.get()) {
                     worldIn.setBlock(helper, SRPBlocks.ParasiteTrunk.get().defaultBlockState());
                     spreadToAir(worldIn, helper);
                     if (SRPConfigSystems.useEvolution) {
                        SRPSaveData.get(worldIn).setTotalKills(SRPSaveData.getDimId(worldIn), SRPConfigSystems.valueBlock, true, worldIn, true, 21);
                     }
                  }
               }
            }
         }

      }
   }

   public static void positionToParasiteBiome(World worldIn, BlockPos pos, int type) {
      byte biomeID = (byte)Biome.get(SRPBiomes.biomeShrouded);
      GameRules rules = worldIn.getGameRules();
      if (rules.getBoolean("srpForceHarlequin")) {
         biomeID = (byte)Biome.get(SRPBiomes.biomeHarlequin);
         int inChunkX = pos.getX() & 15;
         int inChunkZ = pos.getZ() & 15;
         Biome currentForced = worldIn.getBiome(pos);
         Biome forced = SRPBiomes.biomeHarlequin;
         if (currentForced != forced) {
            worldIn.registryAccess(pos).registryOrThrow()[inChunkZ << 4 | inChunkX] = biomeID;
            worldIn.registryAccess(pos).func_76630_e();
            worldIn.func_72975_g(pos.getX(), pos.getZ(), 0, pos.getY());
         }
      } else {
         Biome target = SRPReference.getBiomeFromInt(type);
         if (target != null) {
            Biome current = worldIn.getBiome(pos);
            if (current != target) {
               biomeID = (byte)Biome.get(target);
               int inChunkX = pos.getX() & 15;
               int inChunkZ = pos.getZ() & 15;
               worldIn.registryAccess(pos).registryOrThrow()[inChunkZ << 4 | inChunkX] = biomeID;
               worldIn.registryAccess(pos).func_76630_e();
               worldIn.func_72975_g(pos.getX(), pos.getZ(), 0, pos.getY());
            }
         }
      }
   }

   public static BlockPos directionToSpread(BlockPos atm, int choice) {
      switch (choice) {
         case 0:
            atm = atm.north();
            break;
         case 1:
            atm = atm.east();
            break;
         case 2:
            atm = atm.west();
            break;
         case 3:
            atm = atm.south();
            break;
         case 4:
            atm = atm.above();
            break;
         default:
            atm = atm.below();
      }

      return atm;
   }

   public static void spreadToAir(World worldIn, BlockPos atm) {
   }

   public static void canInfestBlock(World worldIn, BlockPos pos, Random rand, int stage, boolean fromVenkrol) {
      BeckonBlockInfestation.beckonInfestation(worldIn, pos, rand, stage, fromVenkrol);
   }
}
