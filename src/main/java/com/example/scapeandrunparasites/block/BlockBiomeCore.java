package com.example.scapeandrunparasites.block;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.PushReaction;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class BlockBiomeCore extends BlockBase {
    public static final IntegerProperty ACTIVE = IntegerProperty.create("active", 0, 3);

    public BlockBiomeCore(Material material, float hardness, boolean tickRandom, float resistance) {
        super(material, hardness, tickRandom, resistance);
        this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, 0));
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.BLOCK;
    }

    @Override
    public boolean removedByPlayer(BlockState state, World world, BlockPos pos, PlayerEntity player, boolean willHarvest, FluidState fluid) {
        boolean flag = super.removedByPlayer(state, world, pos, player, willHarvest, fluid);
        if (!world.isClientSide && state.getValue(ACTIVE) > 0) {
            // TODO: Call ParasiteEventWorld.removeHeartInWorld(world, pos) once ported
        }
        return flag;
    }

    @Override
    public void onBlockExploded(BlockState state, World worldIn, BlockPos pos, Explosion explosionIn) {
        if (!worldIn.isClientSide) {
            // TODO: Call ParasiteEventWorld.removeHeartInWorld(worldIn, pos) once ported
            super.onBlockExploded(state, worldIn, pos, explosionIn);
        }
    }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 3)) return;

        int meta = state.getValue(ACTIVE);
        if (meta > 0) {
            // TODO: Query ParasiteEventWorld.getHeartAgePostion(worldIn, pos) & grow WorldGenParasiteNodeCore once ported
        }
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }
}
