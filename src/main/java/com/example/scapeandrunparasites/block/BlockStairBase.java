package com.example.scapeandrunparasites.block;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.StairsBlock;

public class BlockStairBase extends StairsBlock {
    public BlockStairBase(String name, boolean creative, BlockState modelState) {
        super(() -> modelState, AbstractBlock.Properties.copy(modelState.getBlock()));
    }
}
