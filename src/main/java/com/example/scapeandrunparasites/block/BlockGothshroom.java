package com.example.scapeandrunparasites.block;

import net.minecraft.state.StateContainer;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import java.util.Arrays;
import java.util.Objects;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockGothshroom extends Block {
   public static final PropertyDirection FACING = PropertyDirection.func_177713_a("facing", Arrays.asList(Direction.values()));
   public static final BooleanProperty GROUP = BooleanProperty.create("group");
   private static final AxisAlignedBB AABB_FLOOR = new AxisAlignedBB((double)0.25F, (double)0.0F, (double)0.25F, (double)0.75F, 0.65, (double)0.75F);
   private static final AxisAlignedBB AABB_CEILING = new AxisAlignedBB((double)0.25F, 0.35, (double)0.25F, (double)0.75F, (double)1.0F, (double)0.75F);
   private static final AxisAlignedBB AABB_NORTH = new AxisAlignedBB((double)0.25F, (double)0.25F, (double)0.0F, (double)0.75F, (double)0.75F, 0.6);
   private static final AxisAlignedBB AABB_SOUTH = new AxisAlignedBB((double)0.25F, (double)0.25F, 0.4, (double)0.75F, (double)0.75F, (double)1.0F);
   private static final AxisAlignedBB AABB_WEST = new AxisAlignedBB((double)0.0F, (double)0.25F, (double)0.25F, 0.6, (double)0.75F, (double)0.75F);
   private static final AxisAlignedBB AABB_EAST = new AxisAlignedBB(0.4, (double)0.25F, (double)0.25F, (double)1.0F, (double)0.75F, (double)0.75F);

   public BlockGothshroom(String name, boolean creative) {
      super(Material.PLANT);
      this.sound(SoundType.GRASS);
      this.strength(0.0F);
      this.friction(0.0F);
      this.noCollission(false);
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.UP).setValue(GROUP, Boolean.FALSE));
      this.setRegistryName("srparasites", name);
      this.canConnectTo("srparasites." + name);
      if (creative) {
         this.getValue(SRPMain.SRP_CREATIVETAB);
      }

      SRPBlocks.SRP_BLOCKS.get().add(this);
      Item itemBlock = new BlockItem(this);
      SRPItems.SRP_ITEMS.get().add(itemBlock.setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
   }

   public boolean getShape(BlockState state) {
      return false;
   }

   public AxisAlignedBB func_180646_a(BlockState state, IBlockReader worldIn, BlockPos pos) {
      return field_185506_k;
   }

   public boolean func_176205_b(IBlockReader worldIn, BlockPos pos) {
      return true;
   }

   public BlockFaceShape func_193383_a(IBlockReader worldIn, BlockState state, BlockPos pos, Direction face) {
      return BlockFaceShape.UNDEFINED;
   }

   public AxisAlignedBB getShape(BlockState state, IBlockReader worldIn, BlockPos pos) {
      switch ((Direction)state.getValue(FACING)) {
         case DOWN:
            return AABB_CEILING;
         case NORTH:
            return AABB_NORTH;
         case SOUTH:
            return AABB_SOUTH;
         case WEST:
            return AABB_WEST;
         case EAST:
            return AABB_EAST;
         case UP:
         default:
            return AABB_FLOOR;
      }
   }

   private static boolean isSRP(Block b) {
      ResourceLocation id = b.getRegistryName();
      return id != null && "srparasites".equals(id.getNamespace());
   }

   private static boolean canAttachTo(World world, BlockPos pos, Direction attachSide) {
      BlockPos supportPos = pos.getCollisionShape(attachSide.getOpposite());
      BlockState support = world.getBlockState(supportPos);
      return isSRP(support.getBlock()) && support.isSideSolid(world, supportPos, attachSide);
   }

   public boolean func_176198_a(World worldIn, BlockPos pos, Direction side) {
      return canAttachTo(worldIn, pos, side);
   }

   public boolean checkBush(World worldIn, BlockPos pos) {
      for(Direction f : Direction.values()) {
         if (canAttachTo(worldIn, pos, f)) {
            return true;
         }
      }

      return false;
   }

   public BlockState func_180642_a(World world, BlockPos pos, Direction facing, float hitX, float hitY, float hitZ, int meta, LivingEntity placer) {
      if (canAttachTo(world, pos, facing)) {
         Direction outward = outwardFromAttach(facing);
         return this.defaultBlockState().setValue(FACING, outward);
      } else {
         return this.defaultBlockState().setValue(FACING, Direction.UP);
      }
   }

   public void onPlace(BlockState state, World worldIn, BlockPos pos, BlockState oldState, boolean isMoving) {
      super.onPlace(state, worldIn, pos, oldState, isMoving);
      this.checkAndDrop(worldIn, pos, state);
   }

   public void createBlockStateDefinition(BlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos) {
      this.checkAndDrop(worldIn, pos, state);
   }

   private void checkAndDrop(World world, BlockPos pos, BlockState state) {
      Direction attachSide = attachFromOutward((Direction)state.getValue(FACING));
      if (!canAttachTo(world, pos, attachSide)) {
         world.destroyBlock(pos, true);
      }

   }

   private static Direction attachFromOutward(Direction outward) {
      return outward.func_176740_k().func_176720_b() ? outward : outward.getOpposite();
   }

   private static Direction outwardFromAttach(Direction attach) {
      return attach.func_176740_k().func_176720_b() ? attach : attach.getOpposite();
   }

   public boolean use(World world, BlockPos pos, BlockState state, PlayerEntity player, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      ItemStack held = player.getItemInHand(hand);
      if (held.isEmpty()) {
         return false;
      } else if (held.getItem() == Item.byBlock(this) && !(Boolean)state.getValue(GROUP)) {
         if (!world.isClientSide) {
            world.setBlock(pos, state.setValue(GROUP, Boolean.TRUE), 2);
            if (!player.abilities.instabuild) {
               held.shrink(1);
            }

            world.playSound((PlayerEntity)null, pos, SoundEvents.field_187577_bU, SoundCategory.BLOCKS, 0.6F, 1.0F);
         }

         return true;
      } else {
         return false;
      }
   }

   public void getDrops(NonNullList<ItemStack> drops, IBlockReader world, BlockPos pos, BlockState state, int fortune) {
      int count = (Boolean)state.getValue(GROUP) ? 2 : 1;

      for(int i = 0; i < count; ++i) {
         drops.add(new ItemStack(Item.byBlock(this)));
      }

   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(FACING, GROUP);
   }

   public int getValue(BlockState state) {
      return ((Direction)state.getValue(FACING)).func_176745_a() & 7 | ((Boolean)state.getValue(GROUP) ? 8 : 0);
   }

   public BlockState func_176203_a(int meta) {
      Direction f = Direction.func_82600_a(meta & 7);
      if (f == null) {
         f = Direction.UP;
      }

      boolean grouped = (meta & 8) != 0;
      return this.defaultBlockState().setValue(FACING, f).setValue(GROUP, grouped);
   }
}
