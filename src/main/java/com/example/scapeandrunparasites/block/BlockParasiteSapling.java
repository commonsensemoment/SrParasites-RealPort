package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.world.gen.feature.WorldGenDeadheadTreeStructure;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTallFlower;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTree;
import com.example.scapeandrunparasites.world.gen.feature.WorldGenParasiteTreeThin;
import java.util.Random;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.block.IGrowable;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.IntegerProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.event.ForgeEventFactory;

public class BlockParasiteSapling extends BushBlock implements IGrowable {
    public static final EnumProperty<EnumType> VARIANT = EnumProperty.create("variant", EnumType.class);
    public static final IntegerProperty STAGE = BlockStateProperties.STAGE;
    protected static final VoxelShape SAPLING_SHAPE = Block.box(1.6D, 0.0D, 1.6D, 14.4D, 12.8D, 14.4D);

    public BlockParasiteSapling() {
        super(AbstractBlock.Properties.of(Material.PLANT)
                .noCollission()
                .randomTicks()
                .instabreak()
                .sound(SoundType.GRASS));
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(VARIANT, EnumType.TREE)
                .setValue(STAGE, 0));
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader worldIn, BlockPos pos, ISelectionContext context) {
        return SAPLING_SHAPE;
    }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 1)) return;
        if (worldIn.getMaxLocalRawBrightness(pos.above()) >= 9 && rand.nextInt(7) == 0) {
            this.advanceTree(worldIn, pos, state, rand);
        }
    }

   public void generateTree(World worldIn, BlockPos pos, BlockState state, Random rand) {
      if (TerrainGen.saplingGrowTree(worldIn, rand, pos)) {
         WorldGenerator worldgenerator = (WorldGenerator)(rand.nextInt(10) == 0 ? new WorldGenBigTree(true) : new WorldGenTrees(true));
         int i = 0;
         int j = 0;
         switch ((EnumType)state.getValue(VARIANT)) {
            case TREE:
               worldgenerator = new WorldGenParasiteTree(true);
               break;
            case TREETHIN:
               worldgenerator = new WorldGenParasiteTreeThin(true);
               break;
            case FLOWERTALL:
               worldgenerator = new WorldGenParasiteTallFlower(true);
               break;
            case CONSUMED:
               worldgenerator = new WorldGenParasiteTree(true);
               break;
            case DEADHEAD:
               worldgenerator = new WorldGenDeadheadTreeStructure(true);
               break;
            case INFESTED:
               worldgenerator = new WorldGenParasiteTallFlower(true);
         }

         worldIn.setBlock(pos, Blocks.AIR.defaultBlockState(), 4);
         if (!worldgenerator.generate(worldIn, rand, pos.offset(i, 0, j))) {
            worldIn.setBlock(pos, state, 4);
         }

      }
   }

   public boolean tryGrowWithInfestedBonemeal(World world, BlockPos pos, BlockState state, Random rand) {
      if ((Integer)state.getValue(STAGE) == 0) {
         return world.setBlock(pos, state.setValue(STAGE, 1), 4);
      } else {
         WorldGenerator g;
         switch ((EnumType)state.getValue(VARIANT)) {
            case CONSUMED:
               g = new WorldGenParasiteTree(true);
               break;
            case DEADHEAD:
               g = new WorldGenDeadheadTreeStructure(true);
               break;
            case INFESTED:
               g = new WorldGenParasiteTallFlower(true);
               break;
            default:
               return false;
         }

         world.setBlock(pos, Blocks.AIR.defaultBlockState(), 4);
         if (!g.generate(world, rand, pos)) {
            world.setBlock(pos, state, 4);
            return false;
         } else {
            return true;
         }
      }
   }

   private boolean generate(World world, BlockPos pos, BlockState original, Random rand, WorldGenerator g) {
      world.setBlock(pos, Blocks.AIR.defaultBlockState(), 4);
      if (!g.generate(world, rand, pos)) {
         world.setBlock(pos, original, 4);
         return false;
      } else {
         return true;
      }
   }

   private WorldGenerator pickExistingGeneratorFor(EnumType type, Random rand) {
      switch (type) {
         case TREE:
            return new WorldGenParasiteTree(true);
         case TREETHIN:
            return new WorldGenParasiteTreeThin(true);
         case FLOWERTALL:
            return new WorldGenParasiteTallFlower(true);
         default:
            return new WorldGenTrees(true);
      }
   }

   public boolean checkBush(World worldIn, BlockPos pos) {
      BlockState ground = worldIn.getBlockState(pos.below());
      return this.checkBush(ground) || this.checkVanillaSaplingSoil(ground);
   }

    public void advanceTree(ServerWorld worldIn, BlockPos pos, BlockState state, Random rand) {
        if (state.getValue(STAGE) == 0) {
            worldIn.setBlock(pos, state.cycle(STAGE), 4);
        } else {
            if (!ForgeEventFactory.saplingGrowTree(worldIn, rand, pos)) return;
            worldIn.setBlock(pos, Blocks.AIR.defaultBlockState(), 4);
            boolean generated = false;
            switch (state.getValue(VARIANT)) {
                case TREE:
                    generated = new WorldGenParasiteTree(true).generate(worldIn, rand, pos);
                    break;
                case TREETHIN:
                    generated = new WorldGenParasiteTreeThin(true).generate(worldIn, rand, pos);
                    break;
                case FLOWERTALL:
                    generated = new WorldGenParasiteTallFlower(true).generate(worldIn, rand, pos);
                    break;
            }
            if (!generated) {
                worldIn.setBlock(pos, state, 4);
            }
        }
    }

    @Override
    public boolean canSurvive(BlockState state, IWorldReader worldIn, BlockPos pos) {
      BlockState ground = worldIn.getBlockState(pos.below());
      if (state.getValue(VARIANT) != BlockParasiteSapling.EnumType.DEADHEAD) {
         return this.checkBush(ground);
      } else {
         return this.checkBush(ground) || this.checkVanillaSaplingSoil(ground);
    }
   }

   protected boolean checkBush(BlockState state) {
      Block b = state.getBlock();
      ResourceLocation id = (ResourceLocation)Block.field_149771_c.func_177774_c(b);
      if (id == null) {
         return false;
      } else if (!"srparasites".equals(id.getNamespace())) {
         return false;
      } else {
         return state.isSolidRender() && state.func_185914_p() && b.func_149730_j(state);
      }
   }

   private boolean checkVanillaSaplingSoil(BlockState state) {
      Block b = state.getBlock();
      return b == Blocks.GRASS_BLOCK || b == Blocks.DIRT || b == Blocks.field_150458_ak;
   }

    @Override
    public boolean isValidBonemealTarget(IBlockReader worldIn, BlockPos pos, BlockState state, boolean isClient) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(World worldIn, Random rand, BlockPos pos, BlockState state) {
        return 0.45D > (double) worldIn.random.nextFloat();
    }

    @Override
    public void performBonemeal(ServerWorld worldIn, Random rand, BlockPos pos, BlockState state) {
        this.advanceTree(worldIn, pos, state, rand);
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(VARIANT, STAGE);
    }

   public static enum EnumType implements IStringSerializable {
      TREE,
      TREETHIN,
      FLOWERTALL,
      CONSUMED,
      DEADHEAD,
      INFESTED;

      public String getSerializedName() {
         return this.name().toLowerCase();
      }

      public String toString() {
         return this.getSerializedName();
      }
   }
}

