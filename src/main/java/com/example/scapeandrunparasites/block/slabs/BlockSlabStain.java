package com.example.scapeandrunparasites.block.slabs;

import net.minecraft.block.Block;
import net.minecraft.state.StateContainer;
import net.minecraft.state.Property;
import net.minecraft.state.properties.SlabType;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.item.ItemBlockVariant;
import java.util.Objects;
import net.minecraft.block.BlockState;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.state.EnumProperty;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public abstract class BlockSlabStain extends BlockSlabBase {
   public static final EnumProperty<EnumType> VARIANT = EnumProperty.create("variant", EnumType.class);

   public BlockSlabStain(Material materialIn, String name, float hardness, boolean creative, boolean tickRandom, SlabBlock half) {
      super(materialIn, name, hardness, tickRandom, tickRandom, half);
      this.setHarvestLevel("shovel", 0);
      this.sound(new SoundType(1.0F, 0.5F, SRPSounds.BLOCKINFEST_BREAK.get(), SRPSounds.BLOCKINFEST_STEP.get(), SRPSounds.BLOCKINFEST_PLACE.get(), SRPSounds.BLOCKINFEST_HIT.get(), SoundEvents.field_187876_fn));
      if (creative) {
         this.getValue(SRPMain.SRP_CREATIVETAB);
      }

      this.field_149783_u = !this.func_176552_j();
      BlockState state = this.stateDefinition.any().setValue(VARIANT, BlockSlabStain.EnumType.DIRT);
      if (!this.func_176552_j()) {
         state = state.setValue(SlabBlock.TYPE, SlabType.BOTTOM);
      }

   }

   public ItemStack getCloneItemStack(World worldIn, BlockPos pos, BlockState state) {
      return new ItemStack(this, 1, ((EnumType)state.getValue(VARIANT)).ordinal());
   }

   public String func_150002_b(int meta) {
      return super.getDescriptionId();
   }

   public Property<?> func_176551_l() {
      return VARIANT;
   }

   public Comparable<?> func_185674_a(ItemStack stack) {
      return BlockSlabStain.EnumType.values()[stack.getDamageValue() & 7];
   }

   public void randomTick(ItemGroup itemIn, NonNullList<ItemStack> items) {
      for(EnumType variant : BlockSlabStain.EnumType.values()) {
         items.add(new ItemStack(this, 1, variant.ordinal()));
      }

   }

   public BlockState func_176203_a(int meta) {
      BlockState state = this.defaultBlockState().setValue(VARIANT, BlockSlabStain.EnumType.values()[meta & 7]);
      if (!this.func_176552_j()) {
         state = state.setValue(SlabBlock.TYPE, (meta & 8) != 0 ? SlabType.TOP : SlabType.BOTTOM);
      }

      return state;
   }

   public int getValue(BlockState state) {
      int meta = ((EnumType)state.getValue(VARIANT)).ordinal();
      if (!this.func_176552_j() && state.getValue(SlabBlock.TYPE) == SlabType.TOP) {
         meta |= 8;
      }

      return meta;
   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(SlabBlock.TYPE, VARIANT);
   }

   public BlockItem getItemBlock() {
      return new ItemBlockVariant(this);
   }

   public Enum[] getVariants() {
      return BlockSlabStain.EnumType.values();
   }

   public ItemStack getPickBlock(BlockState state, RayTraceResult target, World world, BlockPos pos, PlayerEntity player) {
      return new ItemStack(Item.byBlock(this.getHalfBlock()), 1, state.getBlock().getValue(state.setValue(SlabBlock.TYPE, SlabType.BOTTOM)));
   }

   public SlabBlock getHalfBlock() {
      return SRPBlocks.ParasiteStainSlabHalf.get();
   }

   public SlabBlock getDoubleBlock() {
      return SRPBlocks.ParasiteStainSlabDouble.get();
   }

   public static enum EnumType implements IStringSerializable {
      DIRT,
      MUD,
      SFLESH,
      FEELER,
      SPORE,
      RED,
      SACKFLESH;

      public String getSerializedName() {
         return this.name().toLowerCase();
      }

      public String toString() {
         return this.getSerializedName();
      }
   }

   public static class BlockSlabStainDouble extends BlockSlabStain {
      public BlockSlabStainDouble(Material materialIn, String name, float hardness, boolean creative, boolean tickRandom, SlabBlock half) {
         super(materialIn, name + "slabdouble", hardness, creative, tickRandom, half);
         SRPBlocks.SRP_BLOCKS.get().add(this);
         SRPItems.SRP_ITEMS.get().add((new BlockItem(this)).setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
      }

      public boolean func_176552_j() {
         return true;
      }
   }

   public static class BlockSlabStainHalf extends BlockSlabStain {
      public BlockSlabStainHalf(Material materialIn, String name, float hardness, boolean creative, boolean tickRandom, SlabBlock half, SlabBlock doubleSlab) {
         super(materialIn, name + "slabhalf", hardness, creative, tickRandom, half);
         SRPBlocks.SRP_BLOCKS.get().add(this);
      }

      public boolean func_176552_j() {
         return false;
      }
   }
}
