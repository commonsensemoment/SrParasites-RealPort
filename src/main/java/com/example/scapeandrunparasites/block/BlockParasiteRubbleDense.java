package com.example.scapeandrunparasites.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.state.EnumProperty;
import net.minecraft.state.StateContainer;
import net.minecraft.util.IStringSerializable;
import net.minecraftforge.common.ToolType;

public class BlockParasiteRubbleDense extends BlockBase {
    public static final EnumProperty<EnumType> VARIANT = EnumProperty.create("variant", EnumType.class);

    public BlockParasiteRubbleDense(Material material, float hardness, boolean tickRandom) {
        super(createProps(material, hardness, hardness, tickRandom)
                .harvestTool(ToolType.PICKAXE)
                .harvestLevel(3));
        this.registerDefaultState(this.stateDefinition.any().setValue(VARIANT, EnumType.WALL));
    }

    @Override
    protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
        builder.add(VARIANT);
    }

    public enum EnumType implements IStringSerializable {
        WALL,
        BIOME,
        COLONY;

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

