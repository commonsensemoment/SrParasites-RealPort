package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.ToolType;

public class BlockInfestedStain extends BlockParasiteSpreading implements IStagedBlock {
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 5);
   public static final BooleanProperty SNOWY = BooleanProperty.create("snowy");

   public IntegerProperty getStageProperty() {
      return STAGE;
   }

   public BlockInfestedStain(Material material, String name, float hardness, boolean creative, boolean infested) {
      super(material, name, hardness, creative, infested);
      this.setHarvestLevel("shovel", 0);
      this.sound(SRPSoundTypes.BECKON);
      this.registerDefaultState(this.stateDefinition.any().setValue(STAGE, 0).setValue(SNOWY, Boolean.FALSE));
   }

    @Override
    public boolean removedByPlayer(BlockState state, World world, BlockPos pos, PlayerEntity player, boolean willHarvest, FluidState fluid) {
        boolean flag = super.removedByPlayer(state, world, pos, player, willHarvest, fluid);
        if (!world.isClientSide && SRPConfigSystems.useEvolution && state.getValue(STAGE) > 0) {
            SRPSaveData.get(world).setTotalKills(SRPSaveData.getDimId(world), -SRPConfigSystems.valueLossBlockStain, true, world, false);
        }
        return flag;
    }

    @Override
    public void tick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 3)) return;
        if (0.5D > rand.nextDouble()) {
            if (worldIn.getBiome(pos) == SRPBiomes.BIOME_PARASITE.get()) {
                worldIn.setBlock(pos, SRPBlocks.ParasiteStain.get().defaultBlockState(), 3);
            } else {
                int heart = ParasiteEventWorld.canBiomeStillExist(worldIn, pos, true);
                if (heart > 0) {
                    ParasiteEventWorld.SpreadBiome(worldIn, pos, heart);
                }
            }
        } else if (0.05D >= rand.nextDouble()) {
            if (!worldIn.getBlockTicks().hasScheduledTick(pos, state.getBlock())) {
                this.randomTick(state, worldIn, pos, rand);
            }
        } else if (!worldIn.getBlockTicks().hasScheduledTick(pos, state.getBlock())) {
            worldIn.getBlockTicks().scheduleTick(pos, state.getBlock(), ParasiteEventWorld.getTimer(state.getValue(STAGE)));
        }
    }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 3)) return;
        ParasiteEventWorld.canInfestBlock(worldIn, pos, rand, state.getValue(STAGE), true);
    }

    @Override
    public void stepOn(World worldIn, BlockPos pos, Entity entityIn) {
        if (!worldIn.isClientSide && entityIn.tickCount % 20 == 0) {
            if (!(entityIn instanceof EntityParasiteBase) && entityIn instanceof LivingEntity && entityIn.tickCount % 400 == 0) {
                if (entityIn instanceof PlayerEntity && ((PlayerEntity) entityIn).isCreative()) {
                    return;
                }
                int meta = worldIn.getBlockState(pos).getValue(STAGE);
                if (worldIn.random.nextInt(4) == 0) {
                    ParasiteEventEntity.spawnTurrets((LivingEntity) entityIn, 4, (byte) 2, meta);
                } else {
                    ParasiteEventEntity.spawnTurrets((LivingEntity) entityIn, 10, (byte) 1, meta);
                }
            }
        }
        super.stepOn(worldIn, pos, entityIn);
    }

   @OnlyIn(Dist.CLIENT)
   public void animateTick(BlockState stateIn, World worldIn, BlockPos pos, Random rand) {
      BlockPos above = pos.above();
      boolean openAbove = worldIn.isEmptyBlock(above) || !worldIn.getBlockState(above).isSideSolid(worldIn, above, Direction.DOWN);
      if (openAbove & rand.nextFloat() < 0.001F) {
         double x = (double)pos.getX() + (double)0.5F + rand.nextDouble() * (double)0.5F;
         double y = (double)pos.getY() + (double)1.0F;
         double z = (double)pos.getZ() + (double)0.5F + rand.nextDouble() * (double)0.5F;
         ParticleSpawner.spawnParticle(SRPEnumParticle.DOT, x, y, z, (double)0.0F, (double)0.0F, (double)0.0F, 17, 74, 20);
      }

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

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(STAGE, SNOWY);
   }

   public BlockState func_176221_a(BlockState state, IBlockReader worldIn, BlockPos pos) {
      BlockState above = worldIn.getBlockState(pos.above());
      boolean snowy = above.getBlock() == Blocks.SNOW_BLOCK || above.getBlock() == Blocks.SNOW;
      return state.setValue(SNOWY, snowy);
   }
}
