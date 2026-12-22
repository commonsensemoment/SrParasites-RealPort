package com.example.scapeandrunparasites.block;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

public class BlockSRPLadder extends LadderBlock {
    public BlockSRPLadder(String name) {
        super(AbstractBlock.Properties.of(Material.DECORATION).strength(0.4F).sound(SoundType.LADDER).noOcclusion());
    }
}
