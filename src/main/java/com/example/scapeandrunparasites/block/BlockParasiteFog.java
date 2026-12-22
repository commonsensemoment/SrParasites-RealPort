package com.example.scapeandrunparasites.block;

import net.minecraft.state.StateContainer;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPSounds;
import java.util.Objects;
import java.util.Random;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.IntegerProperty;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.shapes.VoxelShapes;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockParasiteFog extends Block {

   public BlockParasiteFog(String name) {
      super(Material.AIR);
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.getValue(SRPMain.SRP_CREATIVETAB);
      this.noCollission(true);
      SRPBlocks.SRP_BLOCKS.get().add(this);
      SRPItems.SRP_ITEMS.get().add((new BlockItem(this)).setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
      this.registerDefaultState(this.stateDefinition.any().setValue(STAGE, 0));
   }

   @OnlyIn(Dist.CLIENT)
   public void animateTick(BlockState state, World world, BlockPos pos, Random rand) {
      if (rand.nextFloat() < 0.1F) {
         double x = (double)pos.getX() + (double)0.5F + rand.nextDouble() * 0.9;
         double y = (double)pos.getY() + 0.05 + rand.nextDouble() * 0.9;
         double z = (double)pos.getZ() + (double)0.5F + rand.nextDouble() * 0.9;
         ParticleSpawner.spawnParticle(SRPEnumParticle.COOLER_FOG, x, y, z, (double)0.0F, (double)0.0F, (double)0.0F, 0, 0, 0);
      }

      if (rand.nextFloat() < 0.005F) {
         world.playLocalSound((double)pos.getX() + (double)0.5F, (double)pos.getY() + (double)0.5F, (double)pos.getZ() + (double)0.5F, SRPSounds.FOG.get(), SoundCategory.AMBIENT, 1.3F, 1.0F, false);
      }

   }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader worldIn, BlockPos pos, ISelectionContext context) {
        return VoxelShapes.empty();
    }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(STAGE);
   }

   public int getValue(BlockState state) {
      return (Integer)state.getValue(STAGE);
   }

   public BlockState func_176203_a(int meta) {
      return this.defaultBlockState().setValue(STAGE, meta & 2);
   }

   public void randomTick(World worldIn, BlockPos pos, BlockState state, Random rand) {
      super.randomTick(worldIn, pos, state, rand);
      int meta = worldIn.getBlockState(pos).getBlock().getValue(worldIn.getBlockState(pos));
      if (meta == 0) {
         worldIn.setBlock(pos, SRPBlocks.ParasiteFog.get().defaultBlockState().setValue(STAGE, 1));
      }

      if (meta == 2) {
         int i1 = pos.getY();
         double l1 = (double)pos.getX();
         double i2 = (double)pos.getZ();
         int BGrange = 2;

         for(int k2 = -1 * BGrange; k2 <= 1 * BGrange; ++k2) {
            for(int l2 = -1 * BGrange; l2 <= 1 * BGrange; ++l2) {
               for(int j = -1 * BGrange; j <= 1 * BGrange; ++j) {
                  double i3 = l1 + (double)k2;
                  double k = (double)(i1 + j);
                  double l = i2 + (double)l2;
                  BlockPos blockpos = new BlockPos(i3, k, l);
                  BlockState iblockstate = worldIn.getBlockState(blockpos);
                  Block block = iblockstate.getBlock();
                  if (block == SRPBlocks.ParasiteFog.get()) {
                     int meta2 = block.getValue(iblockstate);
                     if (meta2 != 2) {
                        worldIn.setBlock(blockpos, SRPBlocks.ParasiteFog.get().defaultBlockState().setValue(STAGE, 2));
                     }
                  }
               }
            }
         }

         worldIn.setBlock(pos, Blocks.AIR.defaultBlockState());
      }

   }

   public boolean use(World worldIn, BlockPos pos, BlockState state, PlayerEntity playerIn, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      ItemStack stack = playerIn.getItemInHand(hand);
      if (!stack.isEmpty() && stack.getItem() == Items.GLASS_BOTTLE) {
         if (!worldIn.isClientSide) {
            if (!playerIn.abilities.instabuild) {
               stack.shrink(1);
            }

            ItemStack fogBottle = new ItemStack(SRPItems.FOG_BOTTLE.get());
            if (!playerIn.inventory.add(fogBottle)) {
               playerIn.drop(fogBottle, false);
            }

            worldIn.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
         }

         return true;
      } else {
         return false;
      }
   }

    @Override
    public boolean canBeReplaced(BlockState state, BlockItemUseContext useContext) {
        return true;
    }

   public boolean skipRendering(BlockState state, IBlockReader world, BlockPos pos, Direction side) {
      BlockPos offsetPos = pos.getCollisionShape(side);
      BlockState other = world.getBlockState(offsetPos);
      return other.getBlock() == this ? false : super.skipRendering(state, world, pos, side);
   }

   public BlockFaceShape func_193383_a(IBlockReader worldIn, BlockState state, BlockPos pos, Direction face) {
      return BlockFaceShape.SOLID;
   }
   public static final IntegerProperty STAGE = IntegerProperty.create("air", 0, 2);
}

