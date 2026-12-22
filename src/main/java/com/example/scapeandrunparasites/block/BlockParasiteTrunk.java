package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.world.biome.BiomeParasiteBase;
import java.util.Random;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.Direction;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.ToolType;

public class BlockParasiteTrunk extends RotatedPillarBlock {
    public static final EnumProperty<EnumType> VARIANT = EnumProperty.create("variant", EnumType.class);

    public BlockParasiteTrunk(Material material, float hardness, boolean tickRandom) {
        super(createTrunkProps(material, hardness, tickRandom));
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(VARIANT, EnumType.TREE)
                .setValue(AXIS, Direction.Axis.Y));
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
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(VARIANT, AXIS);
    }

   public void randomTick(World worldIn, BlockPos pos, BlockState state, Random rand) {
      if (worldIn.isAreaLoaded(pos, 3)) {
         if (worldIn.getBiome(pos) instanceof BiomeParasiteBase) {
            BlockParasiteSpreading.spreadBiomeBlockTrunk(worldIn, pos, rand);
         }

      }
   }

   public boolean canSustainLeaves(BlockState state, IBlockReader world, BlockPos pos) {
      return state.getValue(VARIANT) == BlockParasiteTrunk.EnumType.DEADHEAD;
   }

   public void onRemove(World worldIn, BlockPos pos, BlockState state) {
      if (state.getValue(VARIANT) == BlockParasiteTrunk.EnumType.DEADHEAD) {
         int range = 4;
         int loadedRange = range + 1;
         if (worldIn.func_175707_a(pos.offset(-loadedRange, -loadedRange, -loadedRange), pos.offset(loadedRange, loadedRange, loadedRange))) {
            for(int x = -range; x <= range; ++x) {
               for(int y = -range; y <= range; ++y) {
                  for(int z = -range; z <= range; ++z) {
                     BlockPos checkPos = pos.offset(x, y, z);
                     BlockState checkState = worldIn.getBlockState(checkPos);
                     if (checkState.getBlock().isLeaves(checkState, worldIn, checkPos)) {
                        checkState.getBlock().beginLeavesDecay(checkState, worldIn, checkPos);
                     }
                  }
               }
            }
         }
      }

      super.onRemove(worldIn, pos, state);
   }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 3)) return;
        if (worldIn.getBiome(pos) == SRPBiomes.BIOME_PARASITE.get()) {
            ParasiteEventWorld.spreadBiomeBlockTrunk(worldIn, pos, rand);
        }
    }

   public BlockState func_176203_a(int meta) {
      EnumType[] all = BlockParasiteTrunk.EnumType.values();
      EnumType variant;
      Direction.Axis axis;
      if (meta >= 12) {
         int ax = meta - 12;
         variant = all[Math.min(4, all.length - 1)];
         axis = ax == 1 ? Axis.X : (ax == 2 ? Axis.Z : Axis.Y);
      } else {
         variant = all[(meta & 3) % all.length];
         int bits = meta & 12;
         axis = bits == 4 ? Axis.X : (bits == 8 ? Axis.Z : Axis.Y);
      }

      return this.defaultBlockState().setValue(VARIANT, variant).setValue(AXIS, axis);
   }

   public BlockState func_180642_a(World worldIn, BlockPos pos, Direction facing, float hitX, float hitY, float hitZ, int meta, LivingEntity placer) {
      EnumType[] all = BlockParasiteTrunk.EnumType.values();
      int idx = Math.min(meta, all.length - 1);
      return this.defaultBlockState().setValue(VARIANT, all[idx]).setValue(AXIS, facing.func_176740_k());
   }

   public int getValue(BlockState state) {
      Direction.Axis ax = (Direction.Axis)state.getValue(AXIS);
      int ord = ((EnumType)state.getValue(VARIANT)).ordinal();
      if (ord == 4) {
         int axIdx = ax == Axis.X ? 1 : (ax == Axis.Z ? 2 : 0);
         return 12 + axIdx;
      } else {
         int axisBits = ax == Axis.X ? 4 : (ax == Axis.Z ? 8 : 0);
         return ord & 3 | axisBits;
      }
   }

   public ItemStack getPickBlock(BlockState state, RayTraceResult target, World world, BlockPos pos, PlayerEntity player) {
      return new ItemStack(Item.byBlock(this), 1, ((EnumType)state.getValue(VARIANT)).ordinal());
   }

   public static enum EnumType implements IStringSerializable {
      BALL,
      TREE,
      PLANT,
      CIRCLE,
      DEADHEAD;

      public String getSerializedName() {
         return this.name().toLowerCase();
      }

      public String toString() {
         return this.getSerializedName();
      }
   }
}
