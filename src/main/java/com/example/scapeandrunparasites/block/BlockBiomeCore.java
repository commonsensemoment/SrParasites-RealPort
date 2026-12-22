package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPSoundTypes;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteNodeCore;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.PushReaction;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class BlockBiomeCore extends BlockBase {
    public static final IntegerProperty ACTIVE = IntegerProperty.create("active", 0, 3);

   public BlockBiomeCore(Material material, String name, float hardness, boolean creative, boolean tickRandom, float resistance) {
      super(material, name, hardness, creative, tickRandom, resistance);
      this.friction(1.0F);
      this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, 0));
      this.sound(SRPSoundTypes.HEART);
   }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.BLOCK;
    }

   public boolean use(World worldIn, BlockPos pos, BlockState state, PlayerEntity playerIn, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      boolean flag = super.use(worldIn, pos, state, playerIn, hand, facing, hitX, hitY, hitZ);
      return worldIn.isClientSide ? flag : flag;
   }

    @Override
    public boolean removedByPlayer(BlockState state, World world, BlockPos pos, PlayerEntity player, boolean willHarvest, FluidState fluid) {
        boolean flag = super.removedByPlayer(state, world, pos, player, willHarvest, fluid);
        if (!world.isClientSide && state.getValue(ACTIVE) > 0) {
            ParasiteEventWorld.removeHeartInWorld(world, pos);
        }
        return flag;
    }

    @Override
    public void onBlockExploded(BlockState state, World worldIn, BlockPos pos, Explosion explosionIn) {
        if (!worldIn.isClientSide) {
            ParasiteEventWorld.removeHeartInWorld(worldIn, pos);
         ParasiteEventWorld.checkNodeStatus(worldIn);
            super.onBlockExploded(state, worldIn, pos, explosionIn);
        }
    }

   public void randomTick(World worldIn, BlockPos pos, BlockState state, Random rand) {
      if (!worldIn.isClientSide) {
         if (worldIn.isAreaLoaded(pos, 3)) {
            int meta = this.getValue(state);
            if (meta > 0) {
               int age = ParasiteEventWorld.getHeartAgePostion(worldIn, pos);
               if (age > meta) {
                  worldIn.setBlock(pos, this.func_176203_a(age));
                  int type = ParasiteEventWorld.canBiomeStillExistType(worldIn, pos, true);
                  switch (age) {
                     case 2:
                        WorldGenParasiteNodeCore tree2 = new WorldGenParasiteNodeCore(false, 2, type);
                        tree2.generate(worldIn, new Random(), pos.above());
                        break;
                     case 3:
                        WorldGenParasiteNodeCore tree3 = new WorldGenParasiteNodeCore(false, 3, type);
                        tree3.generate(worldIn, new Random(), pos.above());
                  }
               }
            }

         }
      }
   }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }
}
