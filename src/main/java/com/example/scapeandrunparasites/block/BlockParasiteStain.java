package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.ToolType;

public class BlockParasiteStain extends BlockParasiteSpreading implements IMetaName {
    public static final EnumProperty<EnumType> VARIANT = EnumProperty.create("variant", EnumType.class);

   public BlockParasiteStain(Material material, String name, float hardness, boolean creative, boolean infested) {
      super(material, name, hardness, creative, infested);
      this.setHarvestLevel("shovel", 0);
      this.sound(SRPSoundTypes.FLESH);
      this.registerDefaultState(this.stateDefinition.any().setValue(VARIANT, BlockParasiteStain.EnumType.DIRT));
   }

   public SoundType getSoundType(BlockState state, World world, BlockPos pos, @Nullable Entity entity) {
      switch ((EnumType)state.getValue(VARIANT)) {
         case DIRT:
            return SoundType.GRAVEL;
         case MUD:
            return SoundType.field_185859_l;
         case SPORE:
            return SoundType.GRASS;
         case FLESH:
         case FEELER:
         case RED:
         case SACKFLESH:
         default:
            return SRPSoundTypes.FLESH;
      }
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

   public static enum EnumType implements IStringSerializable {
      DIRT,
      MUD,
      FLESH,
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
}
