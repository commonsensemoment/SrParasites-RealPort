package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.entity.monster.pure.preeminent.EntityTenn;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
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

   public BlockColonyCore(Material material, String name, float hardness, boolean creative, boolean tickRandom, float resistance) {
      super(material, name, hardness, creative, tickRandom, resistance);
      this.sound(SRPSoundTypes.FLESH);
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
         ParasiteEventWorld.checkColonyStatus(worldIn);
            super.onBlockExploded(state, worldIn, pos, explosionIn);
        }
    }

   public void onRemove(World worldIn, BlockPos pos, BlockState state) {
      if (!worldIn.isClientSide && this.getValue(state) > 0) {
         ParasiteEventWorld.removeColonyInWorld(worldIn, pos);
         ParasiteEventWorld.checkColonyStatus(worldIn);
      }

      super.onRemove(worldIn, pos, state);
   }

   public void randomTick(World worldIn, BlockPos pos, BlockState state, Random rand) {
      if (!worldIn.isClientSide) {
         if (worldIn.isAreaLoaded(pos, 3)) {
            this.getValue(state);
         }
      }
   }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }
}
