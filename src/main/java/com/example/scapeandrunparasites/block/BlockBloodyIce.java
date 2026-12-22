package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.PushReaction;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockBloodyIce extends BlockParasiteSpreading {
    public BlockBloodyIce(Material material, float hardness, boolean tickRandom) {
        super(createProps(material, hardness, hardness, tickRandom)
                .friction(0.98F)
                .sound(SoundType.GLASS)
                .noOcclusion());
    }

    public BlockBloodyIce(Material material, float hardness, boolean tickRandom, float resistance) {
        super(createProps(material, hardness, resistance, tickRandom)
                .friction(0.98F)
                .sound(SoundType.GLASS)
                .noOcclusion());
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
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.NORMAL;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean skipRendering(BlockState state, BlockState adjacentBlockState, Direction side) {
        return adjacentBlockState.is(this) || super.skipRendering(state, adjacentBlockState, side);
    }

   public void func_180658_a(World worldIn, BlockPos pos, Entity entityIn, float fallDistance) {
      super.func_180658_a(worldIn, pos, entityIn, fallDistance);
      if (!worldIn.isClientSide) {
         if (entityIn instanceof PlayerEntity) {
            if (SRPConfigWorld.bloodyIceBreakOnHardLanding) {
               if (!((double)fallDistance < SRPConfigWorld.bloodyIceBreakFallDistance)) {
                  int diameter = SRPConfigWorld.bloodyIceBreakDiameter;
                  if (diameter < 1) {
                     diameter = 1;
                  }

                  int radius = (diameter - 1) / 2;

                  for(int dx = -radius; dx <= radius; ++dx) {
                     for(int dz = -radius; dz <= radius; ++dz) {
                        BlockPos p = pos.offset(dx, 0, dz);
                        BlockState st = worldIn.getBlockState(p);
                        if (st.getBlock() == this) {
                           worldIn.func_175718_b(2001, p, Block.getId(st));
                           worldIn.destroyBlock(p, true);
                        }
                     }
                  }

               }
            }
         }
      }
   }

   public BlockBloodyIce(Material material, String name, float hardness, boolean creative, boolean infested) {
      super(material, name, hardness, creative, infested);
      this.friction = 0.98F;
      this.sound(SoundType.GLASS);
      this.ignoreSimilarity = false;
   }
}
