package com.example.scapeandrunparasites.block;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.StairsBlock;

public class BlockHarleskinnStairs extends StairsBlock {
    public BlockHarleskinnStairs(BlockState modelState, String registryName) {
        super(() -> modelState, AbstractBlock.Properties.copy(modelState.getBlock()));
    }
}
