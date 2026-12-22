package com.example.scapeandrunparasites.block;

import net.minecraft.state.StateContainer;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.client.IModelSRP;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import java.util.Objects;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.MobEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockDeadheadLeaves extends Block implements IModelSRP {
   public static final BooleanProperty DECAYABLE = BooleanProperty.create("decayable");
   public static final BooleanProperty CHECK_DECAY = BooleanProperty.create("check_decay");
   public static final BooleanProperty SNOWY = BooleanProperty.create("snowy");
   private int[] surroundings;

   public BlockDeadheadLeaves(String name) {
      super(Material.LEAVES);
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.getValue(SRPMain.SRP_CREATIVETAB);
      this.strength(0.2F);
      this.sound(SoundType.GRASS);
      this.noCollission(true);
      this.registerDefaultState(this.stateDefinition.any().setValue(DECAYABLE, true).setValue(CHECK_DECAY, false).setValue(SNOWY, false));
      SRPBlocks.SRP_BLOCKS.get().add(this);
      SRPItems.SRP_ITEMS.get().add((new BlockItem(this)).setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
   }

   public void randomTick(World world, BlockPos pos, BlockState state, Random rand) {
      if (!world.isClientSide) {
         if ((Boolean)state.getValue(CHECK_DECAY) && (Boolean)state.getValue(DECAYABLE)) {
            int decayDistance = 7;
            int checkRadius = decayDistance + 1;
            int arraySize = 32;
            int arrayArea = arraySize * arraySize;
            int arrayCenter = arraySize / 2;
            if (this.surroundings == null) {
               this.surroundings = new int[arraySize * arraySize * arraySize];
            }

            if (world.func_175707_a(pos.offset(-checkRadius, -checkRadius, -checkRadius), pos.offset(checkRadius, checkRadius, checkRadius))) {
               BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();

               for(int x = -decayDistance; x <= decayDistance; ++x) {
                  for(int y = -decayDistance; y <= decayDistance; ++y) {
                     for(int z = -decayDistance; z <= decayDistance; ++z) {
                        mutablePos.set(pos.getX() + x, pos.getY() + y, pos.getZ() + z);
                        BlockState checkState = world.getBlockState(mutablePos);
                        Block checkBlock = checkState.getBlock();
                        int index = (x + arrayCenter) * arrayArea + (y + arrayCenter) * arraySize + z + arrayCenter;
                        if (checkBlock.canSustainLeaves(checkState, world, mutablePos)) {
                           this.surroundings[index] = 0;
                        } else if (checkBlock.isLeaves(checkState, world, mutablePos)) {
                           this.surroundings[index] = -2;
                        } else {
                           this.surroundings[index] = -1;
                        }
                     }
                  }
               }

               for(int distance = 1; distance <= decayDistance; ++distance) {
                  for(int x = -decayDistance; x <= decayDistance; ++x) {
                     for(int y = -decayDistance; y <= decayDistance; ++y) {
                        for(int z = -decayDistance; z <= decayDistance; ++z) {
                           int index = (x + arrayCenter) * arrayArea + (y + arrayCenter) * arraySize + z + arrayCenter;
                           if (this.surroundings[index] == distance - 1) {
                              if (this.surroundings[index - arrayArea] == -2) {
                                 this.surroundings[index - arrayArea] = distance;
                              }

                              if (this.surroundings[index + arrayArea] == -2) {
                                 this.surroundings[index + arrayArea] = distance;
                              }

                              if (this.surroundings[index - arraySize] == -2) {
                                 this.surroundings[index - arraySize] = distance;
                              }

                              if (this.surroundings[index + arraySize] == -2) {
                                 this.surroundings[index + arraySize] = distance;
                              }

                              if (this.surroundings[index - 1] == -2) {
                                 this.surroundings[index - 1] = distance;
                              }

                              if (this.surroundings[index + 1] == -2) {
                                 this.surroundings[index + 1] = distance;
                              }
                           }
                        }
                     }
                  }
               }

               int centerIndex = arrayCenter * arrayArea + arrayCenter * arraySize + arrayCenter;
               if (this.surroundings[centerIndex] >= 0) {
                  world.setBlock(pos, state.setValue(CHECK_DECAY, false), 4);
               } else {
                  world.destroyBlock(pos, true);
               }

            }
         }
      }
   }

   public void beginLeavesDecay(BlockState state, World world, BlockPos pos) {
      if ((Boolean)state.getValue(DECAYABLE) && !(Boolean)state.getValue(CHECK_DECAY)) {
         world.setBlock(pos, state.setValue(CHECK_DECAY, true), 4);
      }

   }

   public boolean isLeaves(BlockState state, IBlockReader world, BlockPos pos) {
      return true;
   }

   public boolean getShape(BlockState state) {
      return false;
   }

   public boolean func_176214_u(BlockState state) {
      return false;
   }

   public BlockState func_176221_a(BlockState state, IBlockReader world, BlockPos pos) {
      BlockState above = world.getBlockState(pos.above());
      boolean snowy = above.getBlock() == Blocks.SNOW_BLOCK || above.getBlock() == Blocks.SNOW;
      return state.setValue(SNOWY, snowy);
   }

   public int getValue(BlockState state) {
      int meta = 0;
      if ((Boolean)state.getValue(DECAYABLE)) {
         meta |= 1;
      }

      if ((Boolean)state.getValue(CHECK_DECAY)) {
         meta |= 2;
      }

      return meta;
   }

   public BlockState func_176203_a(int meta) {
      return this.defaultBlockState().setValue(DECAYABLE, (meta & 1) != 0).setValue(CHECK_DECAY, (meta & 2) != 0);
   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(DECAYABLE, CHECK_DECAY, SNOWY);
   }

   public boolean canCreatureSpawn(BlockState state, IBlockReader world, BlockPos pos, MobEntity.SpawnPlacementType type) {
      return type == SpawnPlacementType.ON_GROUND;
   }

   public boolean func_149700_E() {
      return true;
   }

   public void registerModels() {
      SRPMain.proxy.modelReg(Item.byBlock(this), 0, "inventory");
   }
}
