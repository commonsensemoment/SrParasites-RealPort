package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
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

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 3)) return;
        // TODO: Hook up BiomeParasite & ParasiteEventWorld.spreadBiomeBlockStain / SpreadBiome once worldgen is ported
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void animateTick(BlockState stateIn, World worldIn, BlockPos pos, Random rand) {
        BlockState above = worldIn.getBlockState(pos.above());
        if (above.isAir()) {
            if (rand.nextDouble() <= (double) SRPConfigSystems.rsBlockParticleS) {
                double d0 = (double) pos.getX() + rand.nextDouble();
                double d1 = (double) pos.getY() + 2.5D;
                double d2 = (double) pos.getZ() + rand.nextDouble();
                worldIn.addParticle(ParticleTypes.MYCELIUM, d0, d1, d2, 0.0D, 0.0D, 0.0D);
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
