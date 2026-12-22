package com.example.scapeandrunparasites.block;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.PressurePlateBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

public class BlockSRPPressurePlate extends PressurePlateBlock {
    public BlockSRPPressurePlate(String name) {
        super(PressurePlateBlock.Sensitivity.EVERYTHING,
                AbstractBlock.Properties.of(Material.WOOD).noCollission().strength(0.5F).sound(SoundType.WOOD));
    }
}
