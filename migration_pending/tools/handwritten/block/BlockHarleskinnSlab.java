package com.example.scapeandrunparasites.block;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraftforge.common.ToolType;
import com.example.scapeandrunparasites.init.SRPSoundTypes;

/** 1.16.5 slabs hold the double state themselves, so only one block is registered per material. */
public class BlockHarleskinnSlab extends SlabBlock {
    public BlockHarleskinnSlab(boolean isDouble, String name, String toolClass, int harvestLevel, SoundType soundType) {
        this(isDouble, name, toolClass, harvestLevel, soundType, 2.0F, 3.0F, true);
    }

    public BlockHarleskinnSlab(boolean isDouble, String name, String toolClass, int harvestLevel, SoundType soundType,
                               float hardness, float resistance, boolean dropsItems) {
        super(props(toolClass, harvestLevel, soundType, hardness, resistance, dropsItems));
    }

    private static AbstractBlock.Properties props(String toolClass, int harvestLevel, SoundType soundType,
                                                  float hardness, float resistance, boolean dropsItems) {
        AbstractBlock.Properties props = AbstractBlock.Properties.of(Material.WOOD)
                .strength(hardness, resistance)
                .sound(soundType == null ? SRPSoundTypes.FLESH : soundType)
                .harvestTool(ToolType.get(toolClass))
                .harvestLevel(harvestLevel);
        if (!dropsItems) {
            props.noDrops();
        }
        return props;
    }
}
