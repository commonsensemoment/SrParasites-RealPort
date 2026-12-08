package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.init.SRPBiomes;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import java.util.Random;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.Direction;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.ToolType;

public class BlockParasiteTrunk extends RotatedPillarBlock {
    public static final EnumProperty<EnumType> VARIANT = EnumProperty.create("variant", EnumType.class);

    public BlockParasiteTrunk(Material material, float hardness, boolean tickRandom) {
        super(createTrunkProps(material, hardness, tickRandom));
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(VARIANT, EnumType.TREE)
                .setValue(AXIS, Direction.Axis.Y));
    }

    private static AbstractBlock.Properties createTrunkProps(Material material, float hardness, boolean tickRandom) {
        AbstractBlock.Properties props = AbstractBlock.Properties.of(material)
                .strength(hardness)
                .harvestTool(ToolType.AXE)
                .harvestLevel(0)
                .sound(SoundType.WOOD);
        if (tickRandom) {
            props.randomTicks();
        }
        return props;
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(VARIANT, AXIS);
    }

    @Override
    public void randomTick(BlockState state, ServerWorld worldIn, BlockPos pos, Random rand) {
        if (!worldIn.isAreaLoaded(pos, 3)) return;
        if (worldIn.getBiome(pos) == SRPBiomes.BIOME_PARASITE.get()) {
            ParasiteEventWorld.spreadBiomeBlockTrunk(worldIn, pos, rand);
        }
    }

    public enum EnumType implements IStringSerializable {
        BALL,
        TREE,
        PLANT;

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
