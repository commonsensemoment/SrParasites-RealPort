package com.example.scapeandrunparasites.block;

import net.minecraft.state.StateContainer;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockAssimilatedPumpkin extends Block {
   public static final PropertyDirection FACING;

   public BlockAssimilatedPumpkin(String regName, boolean glowing) {
      super(Material.field_151572_C);
      this.setRegistryName(regName);
      this.canConnectTo("srparasites." + regName);
      this.strength(1.0F);
      this.sound(SoundType.WOOD);
      this.getValue(SRPMain.SRP_CREATIVETAB);
      if (glowing) {
         this.func_149715_a(1.0F);
      }

      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
      SRPBlocks.SRP_BLOCKS.get().add(this);
      SRPItems.SRP_ITEMS.get().add((new ItemAssimilatedPumpkin(this)).setRegistryName(this.getRegistryName()));
   }

   public BlockState func_180642_a(World world, BlockPos pos, Direction facing, float hitX, float hitY, float hitZ, int meta, LivingEntity placer) {
      Direction dir = placer.getDirection().getOpposite();
      return this.defaultBlockState().setValue(FACING, dir);
   }

   public int getValue(BlockState state) {
      return ((Direction)state.getValue(FACING)).get2DDataValue();
   }

   public BlockState func_176203_a(int meta) {
      return this.defaultBlockState().setValue(FACING, Direction.func_176731_b(meta & 3));
   }

   public BlockState func_185499_a(BlockState state, Rotation rot) {
      return state.setValue(FACING, rot.func_185831_a((Direction)state.getValue(FACING)));
   }

   public BlockState func_185471_a(BlockState state, Mirror mirror) {
      return state.func_185907_a(mirror.func_185800_a((Direction)state.getValue(FACING)));
   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(FACING);
   }

   public boolean getShape(BlockState state) {
      return false;
   }

   static {
      FACING = HorizontalBlock.FACING;
   }

   public static class ItemAssimilatedPumpkin extends BlockItem {
      public ItemAssimilatedPumpkin(Block block) {
         super(block);
      }

      public boolean isValidArmor(ItemStack stack, EquipmentSlotType slot, Entity entity) {
         return slot == EquipmentSlotType.HEAD;
      }

      public EquipmentSlotType getEquipmentSlot(ItemStack stack) {
         return EquipmentSlotType.HEAD;
      }

      public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
         ItemStack held = player.getItemInHand(hand);
         ItemStack head = player.getItemBySlot(EquipmentSlotType.HEAD);
         if (head.isEmpty()) {
            ItemStack one = held.copy();
            one.func_190920_e(1);
            player.setItemSlot(EquipmentSlotType.HEAD, one);
            held.shrink(1);
            return new ActionResult(ActionResultType.SUCCESS, held);
         } else {
            return super.use(world, player, hand);
         }
      }
   }
}
