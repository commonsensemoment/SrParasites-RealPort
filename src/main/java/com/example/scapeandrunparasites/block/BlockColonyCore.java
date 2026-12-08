package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.monster.pure.preeminent.EntityTenn;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.PushReaction;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.registries.ForgeRegistries;

public class BlockColonyCore extends BlockBase {
    public static final IntegerProperty ACTIVE = IntegerProperty.create("active", 0, 3);

    public BlockColonyCore(Material material, float hardness, boolean tickRandom, float resistance) {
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
            ParasiteEventWorld.removeColonyInWorld(world, pos);
        }
        return flag;
    }

    @Override
    public void onBlockExploded(BlockState state, World worldIn, BlockPos pos, Explosion explosionIn) {
        if (!worldIn.isClientSide) {
            ParasiteEventWorld.removeColonyInWorld(worldIn, pos);
            super.onBlockExploded(state, worldIn, pos, explosionIn);
        }
    }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 3)) return;

        int meta = state.getValue(ACTIVE);
        if (meta > 0) {
            AxisAlignedBB box = new AxisAlignedBB(pos).inflate(20.0D, 5.0D, 20.0D);
            List<EntityTenn> moblist = worldIn.getEntitiesOfClass(EntityTenn.class, box);
            if (moblist.isEmpty()) {
                ParasiteEventEntity.spawnFromBlock(worldIn, new String[]{"srparasites:architect;1"}, 5, pos.above());
                ParasiteEventEntity.spawnFromBlock(worldIn, new String[]{"srparasites:architect;1"}, 5, pos.above());
            }
        }
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }
}
