package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.ToolType;

public class BlockParasiteRubble extends BlockParasiteSpreading implements IMetaName {
    public static final EnumProperty<EnumType> VARIANT = EnumProperty.create("variant", EnumType.class);

   public BlockParasiteRubble(Material material, String name, float hardness, boolean creative, boolean infested) {
      super(material, name, hardness, creative, infested);
      this.setHarvestLevel("pickaxe", 1);
      this.registerDefaultState(this.stateDefinition.any().setValue(VARIANT, BlockParasiteRubble.EnumType.BONE));
   }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(VARIANT);
    }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 3)) return;
        if (worldIn.getBiome(pos) == SRPBiomes.BIOME_PARASITE.get()) {
            ParasiteEventWorld.spreadBiomeBlockStain(worldIn, pos, rand);
        } else {
            int heart = ParasiteEventWorld.canBiomeStillExist(worldIn, pos, true);
            if (heart > 0) {
                ParasiteEventWorld.SpreadBiome(worldIn, pos, heart);
            }
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void animateTick(BlockState stateIn, World worldIn, BlockPos pos, Random rand) {
        Block above = worldIn.getBlockState(pos.above()).getBlock();
        if (above == Blocks.AIR || above == SRPBlocks.ParasiteBush.get()) {
            if (rand.nextDouble() <= (double) SRPConfigSystems.rsBlockParticleS) {
                ParticleSpawner.spawnParticle(SRPEnumParticle.SPORE,
                        (double) pos.getX() + rand.nextDouble(),
                        (double) pos.getY() + 2.5D,
                        (double) pos.getZ() + rand.nextDouble(),
                        0.0D, 0.0D, 0.0D, 0, 0, 0);
            }
        }
    }

   public BlockState func_176221_a(BlockState state, IBlockReader worldIn, BlockPos pos) {
      Block block = worldIn.getBlockState(pos.above()).getBlock();
      switch ((EnumType)state.getValue(VARIANT)) {
         case WEATHB:
            if (block != Blocks.SNOW_BLOCK && block != Blocks.SNOW) {
               return state;
            }

            return state.setValue(VARIANT, BlockParasiteRubble.EnumType.WEATHBS);
         case WEATHBS:
            if (block != Blocks.SNOW_BLOCK && block != Blocks.SNOW) {
               return state.setValue(VARIANT, BlockParasiteRubble.EnumType.WEATHB);
            }

            return state.setValue(VARIANT, BlockParasiteRubble.EnumType.WEATHBS);
         case WEATHBC:
            if (block != Blocks.SNOW_BLOCK && block != Blocks.SNOW) {
               return state;
            }

            return state.setValue(VARIANT, BlockParasiteRubble.EnumType.WEATHBCS);
         case WEATHBCS:
            if (block != Blocks.SNOW_BLOCK && block != Blocks.SNOW) {
               return state.setValue(VARIANT, BlockParasiteRubble.EnumType.WEATHBC);
            }

            return state.setValue(VARIANT, BlockParasiteRubble.EnumType.WEATHBCS);
         case WEATHFS:
            if (block != Blocks.SNOW_BLOCK && block != Blocks.SNOW) {
               return state;
            }

            return state.setValue(VARIANT, BlockParasiteRubble.EnumType.WEATHFSS);
         case WEATHFSS:
            if (block != Blocks.SNOW_BLOCK && block != Blocks.SNOW) {
               return state.setValue(VARIANT, BlockParasiteRubble.EnumType.WEATHFS);
            }

            return state.setValue(VARIANT, BlockParasiteRubble.EnumType.WEATHFSS);
         default:
            return state;
      }
   }

   public static enum EnumType implements IStringSerializable {
      FLESH,
      BONE,
      STONE,
      STONEDEBRIS,
      WOOD,
      BRICKS,
      METAL,
      OBSIDIAN,
      FUNGUS,
      WEATHB,
      WEATHBS,
      WEATHBC,
      WEATHBCS,
      WEATHFS,
      WEATHFSS;

      public String getSerializedName() {
         return this.name().toLowerCase();
      }

      public String toString() {
         return this.getSerializedName();
      }
   }
}

