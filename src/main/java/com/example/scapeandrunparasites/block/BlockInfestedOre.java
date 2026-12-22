package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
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

public class BlockInfestedOre extends BlockBase {
    public static final EnumProperty<EnumType> VARIANT = EnumProperty.create("variant", EnumType.class);

    public BlockInfestedOre(Material material, float hardness, boolean tickRandom) {
        super(createProps(material, hardness, hardness, tickRandom)
                .harvestTool(ToolType.PICKAXE)
                .harvestLevel(1)
                .sound(new net.minecraftforge.common.util.ForgeSoundType(1.0F, 0.5F,
                        SRPSounds.BLOCKINFEST_BREAK,
                        SRPSounds.BLOCKINFEST_STEP,
                        SRPSounds.BLOCKINFEST_PLACE,
                        SRPSounds.BLOCKINFEST_HIT,
                        () -> SoundEvents.STONE_FALL)));
        this.registerDefaultState(this.stateDefinition.any().setValue(VARIANT, EnumType.CO));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(VARIANT);
    }

   public boolean removedByPlayer(BlockState state, World world, BlockPos pos, PlayerEntity player, boolean willHarvest) {
      this.playerWillDestroy(world, pos, state, player);
      return world.setBlock(pos, Blocks.AIR.defaultBlockState(), world.isClientSide ? 11 : 3);
   }

   public void randomTick(World worldIn, BlockPos pos, BlockState state, Random rand) {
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
        if (above == net.minecraft.block.Blocks.AIR || above == SRPBlocks.ParasiteBush.get()) {
            if (rand.nextDouble() <= (double) SRPConfigSystems.rsBlockParticleS) {
                double d0 = (double) pos.getX() + rand.nextDouble();
                double d1 = (double) pos.getY() + 2.5D;
                double d2 = (double) pos.getZ() + rand.nextDouble();
                ParticleSpawner.spawnParticle(SRPEnumParticle.SPORE, d0, d1, d2, 0.0D, 0.0D, 0.0D, 0, 0, 0);
            }
        }
    }

    public enum EnumType implements IStringSerializable {
        CO,
        DIA,
        EME,
        GOL,
        IRO,
        LAP,
        RED,
        UN;

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase();
        }

        @Override
        public String toString() {
            return this.getSerializedName();
        }
    }
}
