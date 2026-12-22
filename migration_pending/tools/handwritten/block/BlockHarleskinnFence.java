package com.example.scapeandrunparasites.block;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import com.example.scapeandrunparasites.init.SRPSoundTypes;

public class BlockHarleskinnFence extends FenceBlock {
    public BlockHarleskinnFence(String registryName) {
        super(AbstractBlock.Properties.of(Material.WOOD, MaterialColor.COLOR_PINK)
                .strength(2.0F, 3.0F)
                .sound(SRPSoundTypes.FLESH));
    }
}
