package com.example.scapeandrunparasites.block;

import net.minecraft.block.Block;
import net.minecraft.state.StateContainer;
import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.biome.BiomeParasiteBase;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.state.IntegerProperty;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockFallingInfestedStain extends BlockFallingBase implements IStagedBlock {
   public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 5);
   public static final BooleanProperty SNOWY = BooleanProperty.create("snowy");

   public IntegerProperty getStageProperty() {
      return STAGE;
   }

   public BlockFallingInfestedStain(Material material, String name, float hardness, boolean creative, boolean tickRandom) {
      super(material, name, hardness, creative, tickRandom);
      this.setHarvestLevel("shovel", 0);
      this.sound(new SoundType(1.0F, 0.5F, SRPSounds.BLOCKINFEST_BREAK.get(), SRPSounds.BLOCKINFEST_STEP.get(), SRPSounds.BLOCKINFEST_PLACE.get(), SRPSounds.BLOCKINFEST_HIT.get(), SoundEvents.field_187876_fn));
      this.registerDefaultState(this.stateDefinition.any().setValue(STAGE, 0).setValue(SNOWY, Boolean.FALSE));
   }

   public boolean removedByPlayer(BlockState state, World world, BlockPos pos, PlayerEntity player, boolean willHarvest) {
      boolean flag = super.removedByPlayer(state, world, pos, player, willHarvest);
      if (world.isClientSide) {
         return flag;
      } else {
         if (SRPConfigSystems.useEvolution && this.getValue(state) > 0) {
            SRPSaveData data = SRPSaveData.get(world);
            data.setTotalKills(SRPSaveData.getDimId(world), -SRPConfigSystems.valueLossBlockStain, true, world, false, 33);
         }

         return flag;
      }
   }

   public void tick(World worldIn, BlockPos pos, BlockState state, Random rand) {
      if (worldIn.isAreaLoaded(pos, 3)) {
         if (rand.nextDouble() < (double)0.5F) {
            if (worldIn.getBiome(pos) instanceof BiomeParasiteBase) {
               worldIn.setBlock(pos, SRPBlocks.ParasiteStain.get().defaultBlockState());
            } else {
               int heart = ParasiteEventWorld.canBiomeStillExist(worldIn, pos, true);
               if (heart > 0) {
                  BlockParasiteSpreading.SpreadBiome(worldIn, pos, heart, ParasiteEventWorld.canBiomeStillExistType(worldIn, pos, true));
               }
            }
         } else if (rand.nextDouble() <= 0.05 && !worldIn.isClientSide) {
            BlockParasiteSpreading.canInfestBlock(worldIn, pos, rand, this.getValue(state), false);
         }

      }
   }

   public void randomTick(World worldIn, BlockPos pos, BlockState state, Random rand) {
      if (worldIn.isAreaLoaded(pos, 3)) {
         super.randomTick(worldIn, pos, state, rand);
      }
   }

   public void stepOn(World worldIn, BlockPos pos, Entity entityIn) {
      super.stepOn(worldIn, pos, entityIn);
   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(STAGE, SNOWY);
   }

   public BlockState func_176221_a(BlockState state, IBlockReader worldIn, BlockPos pos) {
      BlockState above = worldIn.getBlockState(pos.above());
      boolean snowy = above.getBlock() == Blocks.SNOW_BLOCK || above.getBlock() == Blocks.SNOW;
      return state.setValue(SNOWY, snowy);
   }

   public int getValue(BlockState state) {
      return (Integer)state.getValue(STAGE);
   }

   public BlockState func_176203_a(int meta) {
      if (meta >= 5) {
         meta = 5;
      }

      return this.defaultBlockState().setValue(STAGE, meta & 7);
   }

   @OnlyIn(Dist.CLIENT)
   public void animateTick(BlockState stateIn, World worldIn, BlockPos pos, Random rand) {
      if (worldIn.getBlockState(pos.above()).getBlock() == Blocks.AIR || worldIn.getBlockState(pos.above()).getBlock() == SRPBlocks.ParasiteBush.get()) {
         int stage = this.getValue(stateIn);
         if (stage == 2) {
            if (rand.nextDouble() <= (double)SRPConfigSystems.rsBlockParticleS) {
               double d0 = (double)pos.getX() + rand.nextDouble();
               double d1 = (double)pos.getY() + (double)2.5F;
               double d2 = (double)pos.getZ() + rand.nextDouble();
               ParticleSpawner.spawnParticle(SRPEnumParticle.SPORE, d0, d1, d2, (double)0.0F, (double)0.0F, (double)0.0F, 0, 0, 0);
            }
         } else if (stage == 3) {
            if (rand.nextDouble() <= (double)SRPConfigSystems.rsBlockParticleF) {
               double d0 = (double)pos.getX() + rand.nextDouble();
               double d1 = (double)pos.getY() + (double)1.5F;
               double d2 = (double)pos.getZ() + rand.nextDouble();
               int g = 200;
               if (rand.nextInt(3) == 0) {
                  g += 50;
               }

               ParticleSpawner.spawnParticle(SRPEnumParticle.FOG, d0, d1, d2, (double)0.0F, 1.0E-4, (double)0.0F, 0, g, 0);
            }

            if (rand.nextDouble() <= (double)SRPConfigSystems.rsBlockParticleS) {
               double d0 = (double)pos.getX() + rand.nextDouble();
               double d1 = (double)pos.getY() + (double)2.5F;
               double d2 = (double)pos.getZ() + rand.nextDouble();
               ParticleSpawner.spawnParticle(SRPEnumParticle.SPORE, d0, d1, d2, (double)0.0F, (double)0.0F, (double)0.0F, 0, 0, 0);
            }
         }

      }
   }
}
