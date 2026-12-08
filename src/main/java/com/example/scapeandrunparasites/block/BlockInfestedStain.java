package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.world.SRPSaveData;
import net.minecraft.block.Blocks;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.ToolType;

public class BlockInfestedStain extends BlockBase {
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 5);

    public BlockInfestedStain(Material material, float hardness, boolean tickRandom) {
        super(createProps(material, hardness, hardness, tickRandom)
                .harvestTool(ToolType.SHOVEL)
                .harvestLevel(0)
                .sound(new net.minecraftforge.common.util.ForgeSoundType(1.0F, 0.5F,
                        SRPSounds.BLOCKINFEST_BREAK,
                        SRPSounds.BLOCKINFEST_STEP,
                        SRPSounds.BLOCKINFEST_PLACE,
                        SRPSounds.BLOCKINFEST_HIT,
                        () -> SoundEvents.STONE_FALL)));
        this.registerDefaultState(this.stateDefinition.any().setValue(STAGE, 0));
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

    @Override
    @OnlyIn(Dist.CLIENT)
    public void animateTick(BlockState stateIn, World worldIn, BlockPos pos, Random rand) {
        Block above = worldIn.getBlockState(pos.above()).getBlock();
        if (above == Blocks.AIR || above == SRPBlocks.ParasiteBush.get()) {
            int stage = stateIn.getValue(STAGE);
            if (stage == 2) {
                if (rand.nextDouble() <= (double) SRPConfigSystems.rsBlockParticleS) {
                    ParticleSpawner.spawnParticle(SRPEnumParticle.SPORE,
                            (double) pos.getX() + rand.nextDouble(),
                            (double) pos.getY() + 2.5D,
                            (double) pos.getZ() + rand.nextDouble(),
                            0.0D, 0.0D, 0.0D, 0, 0, 0);
                }
            } else if (stage == 3) {
                if (rand.nextDouble() <= (double) SRPConfigSystems.rsBlockParticleF) {
                    int g = 200 + (rand.nextInt(3) == 0 ? 50 : 0);
                    ParticleSpawner.spawnParticle(SRPEnumParticle.FOG,
                            (double) pos.getX() + rand.nextDouble(),
                            (double) pos.getY() + 1.5D,
                            (double) pos.getZ() + rand.nextDouble(),
                            0.0D, 1.0E-4D, 0.0D, 0, g, 0);
                }
                if (rand.nextDouble() <= (double) SRPConfigSystems.rsBlockParticleS) {
                    ParticleSpawner.spawnParticle(SRPEnumParticle.SPORE,
                            (double) pos.getX() + rand.nextDouble(),
                            (double) pos.getY() + 2.5D,
                            (double) pos.getZ() + rand.nextDouble(),
                            0.0D, 0.0D, 0.0D, 0, 0, 0);
                }
            }
        }
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }
}
