package com.example.scapeandrunparasites.block;

import net.minecraft.block.SlabBlock;
import net.minecraft.block.material.Material;

public class BlockSlabBase extends SlabBlock {
    public BlockSlabBase(Material materialIn, float hardness) {
        super(BlockBase.createProps(materialIn, hardness, hardness, false));
    }
}
