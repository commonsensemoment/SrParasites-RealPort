package com.example.scapeandrunparasites.block;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.WallBlock;

public class BlockWallBase extends WallBlock {
    public BlockWallBase(String name, boolean creative, Block modelBlock) {
        super(AbstractBlock.Properties.copy(modelBlock));
    }
}
