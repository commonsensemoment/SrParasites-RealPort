package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.Objects;
import java.util.Random;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BushBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.potion.EffectInstance;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.IWorldReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class BlockGore extends BushBlock {
    protected static final VoxelShape GORE_SHAPE = Block.box(1.6D, 0.0D, 1.6D, 14.4D, 12.8D, 14.4D);
    public static final EnumProperty<EnumType> VARIANT = EnumProperty.create("variant", EnumType.class);

   public BlockGore(String name) {
      super(Material.REPLACEABLE_PLANT);
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.sound(SRPSoundTypes.FLESH);
      this.registerDefaultState(this.stateDefinition.any().setValue(VARIANT, BlockGore.EnumType.SMALL));
      this.getValue(SRPMain.SRP_CREATIVETAB);
      this.noCollission(true);
      this.strength(0.4F);
      this.setHarvestLevel("shovel", 0);
      SRPBlocks.SRP_BLOCKS.get().add(this);
      Item itemBlock = this.getItemBlock();
      SRPItems.SRP_ITEMS.get().add(itemBlock.setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
   }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader worldIn, BlockPos pos, ISelectionContext context) {
        return GORE_SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, IBlockReader worldIn, BlockPos pos) {
        return state.getMaterial().isSolid();
    }

    @Override
    public boolean canSurvive(BlockState state, IWorldReader worldIn, BlockPos pos) {
        BlockPos below = pos.below();
        return this.mayPlaceOn(worldIn.getBlockState(below), worldIn, below);
    }

    @Override
    public void entityInside(BlockState state, World worldIn, BlockPos pos, Entity entityIn) {
        if (!worldIn.isClientSide) {
            if (0.5D > worldIn.random.nextDouble() && entityIn.tickCount % 20 != 0) {
                return;
            }
            boolean isParasite = entityIn.getType().getRegistryName() != null
                    && SRPMain.MOD_ID.equals(entityIn.getType().getRegistryName().getNamespace());
            if (!isParasite && entityIn instanceof LivingEntity) {
                LivingEntity target = (LivingEntity) entityIn;
            if (!target.hasEffect(SRPPotions.COTH_E.get()) && !target.hasEffect(SRPPotions.EPEL_E.get())) {
                            target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                }
            }
        }
        super.entityInside(state, worldIn, pos, entityIn);
    }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        int chance = 10;
        EnumType variant = state.getValue(VARIANT);
         if (c == BlockGore.EnumType.BIG) {
            chance = 45;
        }
        if (worldIn.random.nextInt(chance) == 0) {
            worldIn.removeBlock(pos, false);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(VARIANT);
    }

   public static enum EnumType implements IStringSerializable {
      FLAT,
      SMALL,
      BIG;

      public String getSerializedName() {
         return this.name().toLowerCase();
      }

      public String toString() {
         return this.getSerializedName();
      }
   }
}
