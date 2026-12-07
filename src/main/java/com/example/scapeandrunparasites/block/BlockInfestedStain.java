package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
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
            // TODO: Deduct SRPConfigSystems.valueLossBlockStain via SRPSaveData once ported
        }
        return flag;
    }

    @Override
    public void tick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 3)) return;
        // TODO: Hook up BiomeParasite conversion & ParasiteEventWorld.canInfestBlock once worldgen is ported
    }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 3)) return;
        // TODO: Call ParasiteEventWorld.canInfestBlock(worldIn, pos, rand, state.getValue(STAGE), true) once ported
    }

    @Override
    public void stepOn(World worldIn, BlockPos pos, Entity entityIn) {
        if (!worldIn.isClientSide && entityIn.tickCount % 20 == 0) {
            boolean isParasite = entityIn.getType().getRegistryName() != null
                    && SRPMain.MOD_ID.equals(entityIn.getType().getRegistryName().getNamespace());
            if (!isParasite && entityIn instanceof LivingEntity && entityIn.tickCount % 400 == 0) {
                if (entityIn instanceof PlayerEntity && ((PlayerEntity) entityIn).isCreative()) {
                    return;
                }
                // TODO: Call ParasiteEventEntity.spawnTurrets once ported
            }
        }
        super.stepOn(worldIn, pos, entityIn);
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void animateTick(BlockState stateIn, World worldIn, BlockPos pos, Random rand) {
        if (worldIn.getBlockState(pos.above()).isAir()) {
            int stage = stateIn.getValue(STAGE);
            if (stage == 2) {
                if (rand.nextDouble() <= (double) SRPConfigSystems.rsBlockParticleS) {
                    worldIn.addParticle(ParticleTypes.MYCELIUM,
                            (double) pos.getX() + rand.nextDouble(),
                            (double) pos.getY() + 2.5D,
                            (double) pos.getZ() + rand.nextDouble(),
                            0.0D, 0.0D, 0.0D);
                }
            } else if (stage == 3) {
                if (rand.nextDouble() <= (double) SRPConfigSystems.rsBlockParticleF) {
                    worldIn.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                            (double) pos.getX() + rand.nextDouble(),
                            (double) pos.getY() + 1.5D,
                            (double) pos.getZ() + rand.nextDouble(),
                            0.0D, 1.0E-4D, 0.0D);
                }
                if (rand.nextDouble() <= (double) SRPConfigSystems.rsBlockParticleS) {
                    worldIn.addParticle(ParticleTypes.MYCELIUM,
                            (double) pos.getX() + rand.nextDouble(),
                            (double) pos.getY() + 2.5D,
                            (double) pos.getZ() + rand.nextDouble(),
                            0.0D, 0.0D, 0.0D);
                }
            }
        }
    }
}
