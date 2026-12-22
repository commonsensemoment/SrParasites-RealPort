package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPBlocks;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;

public class BlockRelay extends Block {
   public BlockRelay(String name) {
      super(Material.METAL);
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.getValue(ItemGroup.field_78028_d);
      this.strength(2.0F);
      this.friction(10.0F);
      SRPBlocks.SRP_BLOCKS.get().add(this);
   }

   public void onRemove(World world, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      if (!world.isClientSide) {
         this.tryFormRelay(world, pos, placer);
      }

      super.onRemove(world, pos, state, placer, stack);
   }

   public void createBlockStateDefinition(BlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
      if (!world.isClientSide) {
         this.tryFormRelay(world, pos, (LivingEntity)null);
      }

      super.createBlockStateDefinition(state, world, pos, blockIn, fromPos);
   }

   public boolean use(World world, BlockPos pos, BlockState state, PlayerEntity player, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      if (!world.isClientSide) {
         if (this.isStructureComplete(world, pos)) {
            List<MobEntity> hostileMobs = world.func_175644_a(MobEntity.class, (e) -> e.isCreatureType(EnumCreatureType.MONSTER, false));
            int parasiteHostileCount = 0;

            for(MobEntity mob : hostileMobs) {
               ResourceLocation rl = EntityList.getType(mob);
               if (rl != null && "srparasites".equals(rl.getNamespace())) {
                  ++parasiteHostileCount;
               }
            }

            double percentage = hostileMobs.isEmpty() ? (double)0.0F : (double)parasiteHostileCount * (double)100.0F / (double)hostileMobs.size();
            player.sendFailure(new StringTextComponent(String.format("§a[DEBUG] Hostile mobs: %d | Parasite hostiles: %d (%.1f%%)", hostileMobs.size(), parasiteHostileCount, percentage)));
         } else {
            player.sendFailure(new StringTextComponent("§c[DEBUG] Structure incomplete."));
         }
      }

      return true;
   }

   private void tryFormRelay(World world, BlockPos pos, @Nullable LivingEntity placer) {
      BlockPos[] candidateMiddles = new BlockPos[]{pos, pos.above(), pos.below()};

      for(BlockPos mid : candidateMiddles) {
         BlockPos bottom = mid.below();
         BlockPos top = mid.above();
         BlockState sBottom = world.getBlockState(bottom);
         BlockState sMiddle = world.getBlockState(mid);
         BlockState sTop = world.getBlockState(top);
         if (sBottom.getBlock() == SRPBlocks.RelayBase.get() && sMiddle.getBlock() == SRPBlocks.RelayMiddle.get() && sTop.getBlock() == SRPBlocks.RelayRoof.get()) {
            Direction facing = Direction.NORTH;
            BlockState controllerState = SRPBlocks.RELAY_CONTROLLER.get().defaultBlockState().setValue(BlockRelayController.FACING, facing);
            world.destroyBlock(mid, false);
            world.destroyBlock(top, false);
            world.setBlock(bottom, controllerState, 2);
            ((BlockRelayController)SRPBlocks.RELAY_CONTROLLER.get()).onRemove(world, bottom, controllerState, placer, ItemStack.EMPTY);
            return;
         }
      }

   }

   private boolean isStructureComplete(World world, BlockPos pos) {
      BlockPos bottom = this.findBottom(world, pos);
      Block base = SRPBlocks.RelayBase.get();
      Block middle = SRPBlocks.RelayMiddle.get();
      Block roof = SRPBlocks.RelayRoof.get();
      boolean isBase = world.getBlockState(bottom).getBlock() == base;
      boolean isMiddle = world.getBlockState(bottom.above()).getBlock() == middle;
      boolean isRoof = world.getBlockState(bottom.above(2)).getBlock() == roof;
      return isBase && isMiddle && isRoof;
   }

   private BlockPos findBottom(World world, BlockPos pos) {
      while(world.getBlockState(pos.below()).getBlock() instanceof BlockRelay) {
         pos = pos.below();
      }

      return pos;
   }

   private static class FakePlacer extends LivingEntity {
      protected FakePlacer(World worldIn) {
         super(worldIn);
      }

      public Iterable<ItemStack> getArmorSlots() {
         return Collections.emptyList();
      }

      public ItemStack getItemBySlot(EquipmentSlotType slotIn) {
         return ItemStack.EMPTY;
      }

      public void setItemSlot(EquipmentSlotType slotIn, ItemStack stack) {
      }

      public EnumHandSide func_184591_cq() {
         return EnumHandSide.RIGHT;
      }
   }
}
