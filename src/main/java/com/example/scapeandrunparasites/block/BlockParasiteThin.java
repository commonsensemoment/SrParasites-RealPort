package com.example.scapeandrunparasites.block;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SixWayBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.LeadItem;
import net.minecraft.state.StateContainer;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorld;
import net.minecraft.world.World;
import net.minecraftforge.common.ToolType;

public class BlockParasiteThin extends SixWayBlock {
    public BlockParasiteThin(float hardness) {
        super(0.125F, AbstractBlock.Properties.of(Material.WOOD)
                .strength(hardness)
                .harvestTool(ToolType.AXE)
                .harvestLevel(0)
                .sound(SoundType.WOOD)
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(NORTH, false)
                .setValue(EAST, false)
                .setValue(SOUTH, false)
                .setValue(WEST, false)
                .setValue(UP, false)
                .setValue(DOWN, false));
    }

    public boolean canConnectTo(IBlockReader worldIn, BlockPos pos, Direction facing) {
        BlockState state = worldIn.getBlockState(pos);
        Block block = state.getBlock();
        boolean sameThin = block == this;
        boolean solidFace = state.isFaceSturdy(worldIn, pos, facing);
        return !isExceptionForConnection(block) && solidFace || sameThin;
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        IBlockReader world = context.getLevel();
        BlockPos pos = context.getClickedPos();
        return this.defaultBlockState()
                .setValue(NORTH, this.canConnectTo(world, pos.north(), Direction.SOUTH))
                .setValue(EAST, this.canConnectTo(world, pos.east(), Direction.WEST))
                .setValue(SOUTH, this.canConnectTo(world, pos.south(), Direction.NORTH))
                .setValue(WEST, this.canConnectTo(world, pos.west(), Direction.EAST))
                .setValue(UP, this.canConnectTo(world, pos.above(), Direction.DOWN))
                .setValue(DOWN, this.canConnectTo(world, pos.below(), Direction.UP));
    }

    @Override
    public BlockState updateShape(BlockState stateIn, Direction facing, BlockState facingState, IWorld worldIn, BlockPos currentPos, BlockPos facingPos) {
        return stateIn.setValue(PROPERTY_BY_DIRECTION.get(facing), this.canConnectTo(worldIn, facingPos, facing.getOpposite()));
    }

    @Override
    public ActionResultType use(BlockState state, World worldIn, BlockPos pos, PlayerEntity playerIn, Hand hand, BlockRayTraceResult hit) {
        if (!worldIn.isClientSide) {
            return LeadItem.bindPlayerMobs(playerIn, worldIn, pos);
        }
        ItemStack stack = playerIn.getItemInHand(hand);
        return (stack.getItem() == Items.LEAD || stack.isEmpty()) ? ActionResultType.SUCCESS : ActionResultType.PASS;
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }
}
