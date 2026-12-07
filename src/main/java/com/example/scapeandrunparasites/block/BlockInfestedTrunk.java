package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.Random;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.ToolType;

public class BlockInfestedTrunk extends RotatedPillarBlock {
    public BlockInfestedTrunk(Material material, float hardness, boolean tickRandom) {
        super(createTrunkProps(material, hardness, tickRandom));
        this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Direction.Axis.Y));
    }

    private static AbstractBlock.Properties createTrunkProps(Material material, float hardness, boolean tickRandom) {
        AbstractBlock.Properties props = AbstractBlock.Properties.of(material)
                .strength(hardness)
                .harvestTool(ToolType.AXE)
                .harvestLevel(0)
                .sound(SoundType.WOOD);
        if (tickRandom) {
            props.randomTicks();
        }
        return props;
    }

    @Override
    public boolean removedByPlayer(BlockState state, World world, BlockPos pos, PlayerEntity player, boolean willHarvest, FluidState fluid) {
        boolean flag = super.removedByPlayer(state, world, pos, player, willHarvest, fluid);
        if (!world.isClientSide && SRPConfigSystems.useEvolution) {
            // TODO: Deduct SRPConfigSystems.valueLossBlockTrunk via SRPSaveData once ported
        }
        return flag;
    }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 3)) return;
        // TODO: Call ParasiteEventWorld.canInfestBlock(worldIn, pos, rand, 2, true) once ported
    }
}
