package com.example.scapeandrunparasites.block;

import net.minecraft.state.StateContainer;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockAlveoli extends BlockBase implements IShearable {
   public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
   public static final BooleanProperty DEPLETED = BooleanProperty.create("depleted");

   public BlockAlveoli() {
      super(Material.CLAY, "alveoli", 1.0F, true, true);
      this.sound(SRPSoundTypes.FLESH);
      this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, Boolean.TRUE).setValue(DEPLETED, Boolean.FALSE));
   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(ACTIVE, DEPLETED);
   }

   public BlockState func_176203_a(int meta) {
      boolean active = (meta & 1) != 0;
      boolean depleted = (meta & 2) != 0;
      return this.defaultBlockState().setValue(ACTIVE, active).setValue(DEPLETED, depleted);
   }

   public int getValue(BlockState state) {
      int m = 0;
      if ((Boolean)state.getValue(ACTIVE)) {
         m |= 1;
      }

      if ((Boolean)state.getValue(DEPLETED)) {
         m |= 2;
      }

      return m;
   }

   public boolean getShape(BlockState s) {
      return false;
   }

   public boolean doesSideBlockRendering(BlockState s, IBlockReader w, BlockPos p, Direction f) {
      return false;
   }

   public boolean use(World w, BlockPos pos, BlockState state, PlayerEntity player, Hand hand, Direction side, float hitX, float hitY, float hitZ) {
      ItemStack held = player.getItemInHand(hand);
      if (held.getItem() == Items.GLASS_BOTTLE) {
         if (!w.isClientSide) {
            if (!player.abilities.instabuild) {
               held.shrink(1);
            }

            ItemStack fluid = new ItemStack(SRPItems.ALVEOLAR_FLUID.get());
            if (!player.inventory.add(fluid)) {
               player.drop(fluid, false);
            }

            w.playSound((PlayerEntity)null, pos, SoundEvents.field_187615_H, SoundCategory.BLOCKS, 1.0F, 1.0F);
            this.setDepleted(w, pos, state);
         }

         return true;
      } else {
         return false;
      }
   }

   public BlockState func_180642_a(World worldIn, BlockPos pos, Direction facing, float hitX, float hitY, float hitZ, int meta, LivingEntity placer) {
      boolean near = this.isNearFollicle(worldIn, pos, 6);
      return this.defaultBlockState().setValue(ACTIVE, near).setValue(DEPLETED, false);
   }

   public void onPlace(BlockState state, World w, BlockPos pos, BlockState oldState, boolean isMoving) {
      super.onPlace(state, w, pos, oldState, isMoving);
      if (!(Boolean)state.getValue(DEPLETED)) {
         boolean near = this.isNearFollicle(w, pos, 6);
         if ((Boolean)state.getValue(ACTIVE) != near) {
            w.setBlock(pos, state.setValue(ACTIVE, near), 2);
         }
      }

   }

   private void setDepleted(World w, BlockPos pos, BlockState state) {
      BlockState s = state.setValue(DEPLETED, true).setValue(ACTIVE, false);
      w.setBlock(pos, s, 3);
      w.getBlockTicks().scheduleTick(pos, this, 1200);
   }

   public void randomTick(World w, BlockPos pos, BlockState state, Random rand) {
      if ((Boolean)state.getValue(DEPLETED)) {
         boolean near = this.isNearFollicle(w, pos, 6);
         w.setBlock(pos, state.setValue(DEPLETED, false).setValue(ACTIVE, near), 3);
      } else {
         boolean near = this.isNearFollicle(w, pos, 6);
         if ((Boolean)state.getValue(ACTIVE) != near) {
            w.setBlock(pos, state.setValue(ACTIVE, near), 3);
         }
      }

   }

   public void createBlockStateDefinition(BlockState state, World w, BlockPos pos, Block blockIn, BlockPos fromPos) {
      if (!(Boolean)state.getValue(DEPLETED)) {
         boolean near = this.isNearFollicle(w, pos, 6);
         if ((Boolean)state.getValue(ACTIVE) != near) {
            w.setBlock(pos, state.setValue(ACTIVE, near), 3);
         }

      }
   }

   private boolean isNearFollicle(World w, BlockPos pos, int r) {
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();

      for(int dx = -r; dx <= r; ++dx) {
         for(int dy = -r; dy <= r; ++dy) {
            for(int dz = -r; dz <= r; ++dz) {
               p.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
               BlockState s = w.getBlockState(p);
               ResourceLocation rl = s.getBlock().getRegistryName();
               if (rl != null) {
                  String path = rl.getPath();
                  if (path.contains("hair_follicle")) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public boolean isShearable(ItemStack item, IBlockReader world, BlockPos pos) {
      return true;
   }

   public List<ItemStack> onSheared(ItemStack item, IBlockReader world, BlockPos pos, int fortune) {
      return Collections.singletonList(new ItemStack(this));
   }
}
